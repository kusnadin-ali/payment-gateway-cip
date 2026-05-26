package com.collage.payment_gateway.service.payment;

import com.collage.payment_gateway.client.BillerAggregatorClient;
import com.collage.payment_gateway.client.CoreBankClient;
import com.collage.payment_gateway.constant.ApiConstant.ErrorResponseMessage;
import com.collage.payment_gateway.constant.ApiConstant.ErrorCode;
import com.collage.payment_gateway.dto.*;
import com.collage.payment_gateway.enums.PaymentMethodType;
import com.collage.payment_gateway.enums.TransactionStatus;
import com.collage.payment_gateway.model.Transaction;
import com.collage.payment_gateway.repository.TransactionRepository;
import com.collage.payment_gateway.util.ResponseUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private static final String KAFKA_TOPIC_PAYMENT_PROCESS = "payment-process";

    private final TransactionRepository transactionRepository;
    private final JdbcTemplate jdbcTemplate;
    private final CoreBankClient coreBankClient;
    private final BillerAggregatorClient billerAggregatorClient;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public ResponseUtil<CommonResponseDTO> processPayment(PaymentRequest paymentRequest) {
        Optional<Transaction> existing = transactionRepository.findByOrderId(paymentRequest.getOrderId());
        if (existing.isPresent()) {
            log.error("Duplicate transaction with orderId={}", paymentRequest.getOrderId());
            return ResponseUtil.error("Duplicate orderId: " + paymentRequest.getOrderId());
        }

        String id = generateId();

        Transaction newTransaction = Transaction.builder()
                .id(id)
                .orderId(paymentRequest.getOrderId())
                .channel(paymentRequest.getChannel())
                .amount(paymentRequest.getAmount())
                .currency(paymentRequest.getCurrency())
                .account(paymentRequest.getAccountNumber())
                .paymentMethod(paymentRequest.getPaymentMethod())
                .status(TransactionStatus.PENDING)
                .build();

        transactionRepository.save(newTransaction);

        CommonResponseDTO response = new CommonResponseDTO();
        response.setTransactionId(newTransaction.getId());
        response.setOrderId(newTransaction.getOrderId());

        try {
            CorebankResponse corebankResponse = validateBalance(paymentRequest, newTransaction, response);

            newTransaction.setCorebankReference(corebankResponse.getCorebankReference());
            response.setCorebankReference(corebankResponse.getCorebankReference());
            transactionRepository.save(newTransaction);

            log.info("Core Bank debit successful for id={}, proceeding to Biller Aggregator", id);

            BillerResponse billerResponse = processPayBiller(paymentRequest, newTransaction, response);
            newTransaction.setBillerReference(billerResponse.getBillerReference());
            newTransaction.setStatus(TransactionStatus.SUCCESS);
            response.setBillerReference(billerResponse.getBillerReference());
            transactionRepository.save(newTransaction);

            log.info("Biller Aggregator pay successful for id={}", id);
            response.setStatus(ErrorCode.SUCCESS);
        } catch (RuntimeException e) {
            log.error("Payment failed for id={}", id, e);
            if (response.getStatus() == null || response.getStatus().isEmpty()) {
                response.setStatus(ErrorCode.FAILED);
            }
            return ResponseUtil.success(response);
        }

        try {
            String payload = objectMapper.writeValueAsString(response);
            kafkaTemplate.send(KAFKA_TOPIC_PAYMENT_PROCESS, response.getTransactionId(), payload);
            log.info("Published payment success event to Kafka topic={} for id={}", KAFKA_TOPIC_PAYMENT_PROCESS, id);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize payment response for Kafka, id={}", id, e);
        }

        return ResponseUtil.success(response);
    }

    @Override
    public ResponseUtil<CommonResponseDTO> getTransactionStatus(String transactionId) {
        Optional<Transaction> transaction = transactionRepository.findById(transactionId);
        if (transaction.isPresent()) {
            CommonResponseDTO response = new CommonResponseDTO();
            response.setTransactionId(transaction.get().getId());
            response.setOrderId(transaction.get().getOrderId());
            response.setStatus(transaction.get().getStatus().toString());
            response.setBillerReference(transaction.get().getBillerReference());
            response.setCorebankReference(transaction.get().getCorebankReference());
            return ResponseUtil.success(response);
        }

        return ResponseUtil.error(ErrorResponseMessage.TRANSACTION_NOT_FOUND, HttpStatus.NOT_FOUND);
    }

    private String generateId() {
        Long seq = jdbcTemplate.queryForObject("SELECT nextval('transaction_seq')", Long.class);
        return "TX" + seq;
    }

    private CorebankResponse validateBalance(PaymentRequest paymentRequest, Transaction transaction, CommonResponseDTO response) {
        log.info("Sending debit request to Core Bank for id={}, account={}, amount={}",
                transaction.getId(), paymentRequest.getAccountNumber(), paymentRequest.getAmount());

        CorebankRequest corebankRequest = new CorebankRequest();
        corebankRequest.setAccount(paymentRequest.getAccountNumber());
        corebankRequest.setAmount(paymentRequest.getAmount());

        CorebankResponse corebankResponse = coreBankClient.debit(corebankRequest);

        log.info("Received Core Bank response for id={}: status={}, reference={}",
                transaction.getId(), corebankResponse.getStatus(), corebankResponse.getCorebankReference());

        if (ErrorCode.CIRCUIT_OPEN.equals(corebankResponse.getStatus())) {
            transaction.setStatus(TransactionStatus.FAILED);
            transactionRepository.save(transaction);
            log.error("Core Bank circuit breaker is open for id={}", transaction.getId());
            response.setStatus(ErrorCode.FAILED);
            response.setMessage("Core Bank circuit breaker is open");
            throw new RuntimeException("Core Bank circuit breaker is open");
        }

        if (ErrorCode.FAILURE.equals(corebankResponse.getStatus())) {
            transaction.setStatus(TransactionStatus.FAILED);
            transactionRepository.save(transaction);
            log.warn("Core Bank debit failed for id={} - insufficient balance", transaction.getId());
            response.setStatus(ErrorCode.FAILED);
            response.setMessage(ErrorResponseMessage.INSUFFICIENT_BALANCE);
            throw new RuntimeException(ErrorResponseMessage.INSUFFICIENT_BALANCE);
        }

        return corebankResponse;
    }

    private BillerResponse processPayBiller(PaymentRequest paymentRequest,Transaction transaction, CommonResponseDTO response) {
        log.info("Process pay request to Biller Aggregator for orderId={}, amount={}",
                paymentRequest.getOrderId(), paymentRequest.getAmount());
        BillerRequest billerRequest = new BillerRequest();
        billerRequest.setAmount(paymentRequest.getAmount());
        billerRequest.setPaymentMethod("VA");
        billerRequest.setOrderId(paymentRequest.getOrderId());

        BillerResponse billerResponse = billerAggregatorClient.pay(billerRequest);

        if (ErrorCode.CIRCUIT_OPEN.equals(billerResponse.getStatus())) {
            transaction.setStatus(TransactionStatus.FAILED);
            transactionRepository.save(transaction);
            log.error("Biller Aggregator circuit breaker is open for id={}", transaction.getId());
            response.setStatus(ErrorCode.FAILED);
            response.setMessage("Biller Aggregator circuit breaker is open");
            throw new RuntimeException("Biller Aggregator circuit breaker is open");
        }

        return billerResponse;
    }
}

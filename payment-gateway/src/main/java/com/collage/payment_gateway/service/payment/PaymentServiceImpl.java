package com.collage.payment_gateway.service.payment;

import com.collage.payment_gateway.dto.CommonResponseDTO;
import com.collage.payment_gateway.dto.PaymentRequest;
import com.collage.payment_gateway.enums.TransactionStatus;
import com.collage.payment_gateway.model.Transaction;
import com.collage.payment_gateway.repository.TransactionRepository;
import com.collage.payment_gateway.util.ResponseUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final TransactionRepository transactionRepository;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public ResponseUtil<CommonResponseDTO> processPayment(PaymentRequest paymentRequest) {
        Optional<Transaction> existing = transactionRepository.findByOrderId(paymentRequest.getOrderId());
        if (existing.isPresent()) {
            log.error("Existing transaction with orderId={}", paymentRequest.getOrderId());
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

        log.info("Processing Get Balance from Core Banking for id={}", id);
        log.info("Processing forward request to Biller Aggregator for id={}", id);

        CommonResponseDTO response = new CommonResponseDTO();
        response.setTransactionId(id);
        response.setOrderId(paymentRequest.getOrderId());
        response.setStatus(TransactionStatus.PENDING.name());
        response.setMessage("Payment submitted successfully");

        return ResponseUtil.success(response);
    }

    @Override
    public ResponseUtil<CommonResponseDTO> getTransactionStatus(String transactionId) {
        return null;
    }

    private String generateId() {
        Long seq = jdbcTemplate.queryForObject("SELECT nextval('transaction_seq')", Long.class);
        return "TX" + seq;
    }
}

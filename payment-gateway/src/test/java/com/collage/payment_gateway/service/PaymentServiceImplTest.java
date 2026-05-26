package com.collage.payment_gateway.service;

import com.collage.payment_gateway.client.BillerAggregatorClient;
import com.collage.payment_gateway.client.CoreBankClient;
import com.collage.payment_gateway.dto.*;
import com.collage.payment_gateway.enums.ChannelType;
import com.collage.payment_gateway.enums.PaymentMethodType;
import com.collage.payment_gateway.enums.TransactionStatus;
import com.collage.payment_gateway.model.Transaction;
import com.collage.payment_gateway.repository.TransactionRepository;
import com.collage.payment_gateway.service.payment.PaymentServiceImpl;
import com.collage.payment_gateway.util.ResponseUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PaymentServiceImplTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private CoreBankClient coreBankClient;

    @Mock
    private BillerAggregatorClient billerAggregatorClient;

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    private PaymentRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = new PaymentRequest();
        validRequest.setOrderId("INV-001");
        validRequest.setChannel(ChannelType.MOBILE_BANKING);
        validRequest.setAmount(new BigDecimal("150000"));
        validRequest.setCurrency("IDR");
        validRequest.setPaymentMethod(PaymentMethodType.VIRTUAL_ACCOUNT);
        validRequest.setAccountNumber("1234567890");
    }

    @Test
    void processPayment_success() throws Exception {
        when(transactionRepository.findByOrderId("INV-001")).thenReturn(Optional.empty());
        when(jdbcTemplate.queryForObject(anyString(), eq(Long.class))).thenReturn(1L);
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> inv.getArgument(0));

        CorebankResponse corebankResponse = new CorebankResponse();
        corebankResponse.setStatus("SUCCESS");
        corebankResponse.setCorebankReference("CB123456789");
        when(coreBankClient.debit(any(CorebankRequest.class))).thenReturn(corebankResponse);

        BillerResponse billerResponse = new BillerResponse();
        billerResponse.setStatus("SUCCESS");
        billerResponse.setBillerReference("BILLER987654321");
        when(billerAggregatorClient.pay(any(BillerRequest.class))).thenReturn(billerResponse);

        String expectedPayload = "{\"transactionId\":\"TX1\",\"status\":\"SUCCESS\"}";
        when(objectMapper.writeValueAsString(any(CommonResponseDTO.class))).thenReturn(expectedPayload);

        ResponseUtil<CommonResponseDTO> result = paymentService.processPayment(validRequest);

        assertThat(result).isNotNull();
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getData()).isNotNull();
        assertThat(result.getData().getStatus()).isEqualTo("SUCCESS");
        assertThat(result.getData().getCorebankReference()).isEqualTo("CB123456789");
        assertThat(result.getData().getBillerReference()).isEqualTo("BILLER987654321");
        verify(transactionRepository, times(3)).save(any(Transaction.class));
        verify(kafkaTemplate).send(eq("payment-process"), anyString(), eq(expectedPayload));
    }

    @Test
    void processPayment_duplicateOrderId_returnsError() {
        Transaction existing = Transaction.builder()
                .id("TX1")
                .orderId("INV-001")
                .status(TransactionStatus.SUCCESS)
                .build();
        when(transactionRepository.findByOrderId("INV-001")).thenReturn(Optional.of(existing));

        ResponseUtil<CommonResponseDTO> result = paymentService.processPayment(validRequest);

        assertThat(result).isNotNull();
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getMessage()).contains("Duplicate orderId");
        verify(transactionRepository, never()).save(any());
        verify(kafkaTemplate, never()).send(anyString(), anyString(), anyString());
    }

    @Test
    void processPayment_coreBankCircuitOpen_returnsFailedStatus() {
        when(transactionRepository.findByOrderId(anyString())).thenReturn(Optional.empty());
        when(jdbcTemplate.queryForObject(anyString(), eq(Long.class))).thenReturn(2L);
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> inv.getArgument(0));

        CorebankResponse corebankResponse = new CorebankResponse();
        corebankResponse.setStatus("CIRCUIT_OPEN");
        corebankResponse.setCorebankReference(null);
        when(coreBankClient.debit(any(CorebankRequest.class))).thenReturn(corebankResponse);

        ResponseUtil<CommonResponseDTO> result = paymentService.processPayment(validRequest);

        assertThat(result).isNotNull();
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getData().getStatus()).isEqualTo("FAILED");
        assertThat(result.getData().getMessage()).contains("circuit breaker");
        verify(kafkaTemplate, never()).send(anyString(), anyString(), anyString());
    }

    @Test
    void processPayment_coreBankFailure_insufficientBalance() {
        when(transactionRepository.findByOrderId(anyString())).thenReturn(Optional.empty());
        when(jdbcTemplate.queryForObject(anyString(), eq(Long.class))).thenReturn(3L);
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> inv.getArgument(0));

        CorebankResponse corebankResponse = new CorebankResponse();
        corebankResponse.setStatus("FAILURE");
        corebankResponse.setCorebankReference(null);
        when(coreBankClient.debit(any(CorebankRequest.class))).thenReturn(corebankResponse);

        ResponseUtil<CommonResponseDTO> result = paymentService.processPayment(validRequest);

        assertThat(result).isNotNull();
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getData().getStatus()).isEqualTo("FAILED");
        assertThat(result.getData().getMessage()).contains("Insufficient balance");
        verify(kafkaTemplate, never()).send(anyString(), anyString(), anyString());
    }

    @Test
    void processPayment_billerCircuitOpen_returnsFailedStatus() {
        when(transactionRepository.findByOrderId(anyString())).thenReturn(Optional.empty());
        when(jdbcTemplate.queryForObject(anyString(), eq(Long.class))).thenReturn(4L);
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> inv.getArgument(0));

        CorebankResponse corebankResponse = new CorebankResponse();
        corebankResponse.setStatus("SUCCESS");
        corebankResponse.setCorebankReference("CB111222333");
        when(coreBankClient.debit(any(CorebankRequest.class))).thenReturn(corebankResponse);

        BillerResponse billerResponse = new BillerResponse();
        billerResponse.setStatus("CIRCUIT_OPEN");
        billerResponse.setBillerReference(null);
        when(billerAggregatorClient.pay(any(BillerRequest.class))).thenReturn(billerResponse);

        ResponseUtil<CommonResponseDTO> result = paymentService.processPayment(validRequest);

        assertThat(result).isNotNull();
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getData().getStatus()).isEqualTo("FAILED");
        assertThat(result.getData().getMessage()).contains("Biller Aggregator circuit breaker is open");
        verify(kafkaTemplate, never()).send(anyString(), anyString(), anyString());
    }

    @Test
    void getTransactionStatus_found() {
        Transaction transaction = Transaction.builder()
                .id("TX10")
                .orderId("INV-001")
                .status(TransactionStatus.SUCCESS)
                .corebankReference("CB123")
                .billerReference("BILLER456")
                .build();
        when(transactionRepository.findById("TX10")).thenReturn(Optional.of(transaction));

        ResponseUtil<CommonResponseDTO> result = paymentService.getTransactionStatus("TX10");

        assertThat(result).isNotNull();
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getData().getTransactionId()).isEqualTo("TX10");
        assertThat(result.getData().getStatus()).isEqualTo("SUCCESS");
        assertThat(result.getData().getCorebankReference()).isEqualTo("CB123");
        assertThat(result.getData().getBillerReference()).isEqualTo("BILLER456");
    }

    @Test
    void getTransactionStatus_notFound() {
        when(transactionRepository.findById("TX999")).thenReturn(Optional.empty());

        ResponseUtil<CommonResponseDTO> result = paymentService.getTransactionStatus("TX999");

        assertThat(result).isNotNull();
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getMessage()).isEqualTo("Transaction Not Found");
    }
}

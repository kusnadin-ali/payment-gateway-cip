package com.collage.biller_aggregator.service;

import com.collage.biller_aggregator.dto.BillerRequest;
import com.collage.biller_aggregator.dto.BillerResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class BillerServiceImplTest {

    private BillerServiceImpl billerService;

    @BeforeEach
    void setUp() {
        billerService = new BillerServiceImpl();
    }

    @Test
    void processPay_returnsSuccessStatus() {
        BillerRequest request = new BillerRequest();
        request.setOrderId("INV-001");
        request.setAmount(new BigDecimal("150000"));
        request.setPaymentMethod("VA");

        ResponseEntity<BillerResponse> response = billerService.processPay(request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo("SUCCESS");
    }

    @Test
    void processPay_returnsBillerReferenceWithCorrectFormat() {
        BillerRequest request = new BillerRequest();
        request.setOrderId("INV-002");
        request.setAmount(new BigDecimal("250000"));
        request.setPaymentMethod("VA");

        ResponseEntity<BillerResponse> response = billerService.processPay(request);

        String ref = response.getBody().getBillerReference();
        assertThat(ref).isNotNull();
        assertThat(ref).startsWith("BILLER");
        String numericPart = ref.substring(6);
        assertThat(numericPart).hasSize(9);
        assertThat(Integer.parseInt(numericPart)).isBetween(100_000_000, 999_999_999);
    }

    @Test
    void processPay_multipleCallsGenerateDifferentReferences() {
        BillerRequest request = new BillerRequest();
        request.setOrderId("INV-003");
        request.setAmount(new BigDecimal("100000"));
        request.setPaymentMethod("VA");

        ResponseEntity<BillerResponse> response1 = billerService.processPay(request);
        ResponseEntity<BillerResponse> response2 = billerService.processPay(request);

        assertThat(response1.getBody().getBillerReference())
                .isNotEqualTo(response2.getBody().getBillerReference());
    }

    @Test
    void processPay_alwaysReturns200() {
        BillerRequest request = new BillerRequest();
        request.setOrderId("INV-004");
        request.setAmount(new BigDecimal("999999999"));
        request.setPaymentMethod("VA");

        ResponseEntity<BillerResponse> response = billerService.processPay(request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void processPay_differentAmounts_allReturnSuccess() {
        BigDecimal[] amounts = {
                new BigDecimal("1"),
                new BigDecimal("50000"),
                new BigDecimal("1000000"),
                new BigDecimal("99999999")
        };

        for (BigDecimal amount : amounts) {
            BillerRequest request = new BillerRequest();
            request.setOrderId("INV-TEST");
            request.setAmount(amount);
            request.setPaymentMethod("VA");

            ResponseEntity<BillerResponse> response = billerService.processPay(request);

            assertThat(response.getBody().getStatus())
                    .as("Amount %s should return SUCCESS", amount)
                    .isEqualTo("SUCCESS");
        }
    }
}

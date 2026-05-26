package com.collage.core_banking.service;

import com.collage.core_banking.constant.ApiConstant;
import com.collage.core_banking.dto.CorebankRequest;
import com.collage.core_banking.dto.CorebankResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class CorebankServiceImplTest {

    private CorebankServiceImpl corebankService;

    @BeforeEach
    void setUp() {
        corebankService = new CorebankServiceImpl();
    }

    @Test
    void getDebit_amountLessThanBalance_returnsSuccess() {
        CorebankRequest request = new CorebankRequest();
        request.setAccount("1234567890");
        request.setAmount(new BigDecimal("299999"));

        ResponseEntity<CorebankResponse> response = corebankService.getDebit(request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(ApiConstant.SUCCESS);
        assertThat(response.getBody().getCorebankReference()).startsWith("CB");
        assertThat(response.getBody().getCorebankReference()).hasSize(11);
    }

    @Test
    void getDebit_amountEqualToBalance_returnsFailure() {
        CorebankRequest request = new CorebankRequest();
        request.setAccount("1234567890");
        request.setAmount(new BigDecimal("300000"));

        ResponseEntity<CorebankResponse> response = corebankService.getDebit(request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(ApiConstant.FAILURE);
    }

    @Test
    void getDebit_amountGreaterThanBalance_returnsFailure() {
        CorebankRequest request = new CorebankRequest();
        request.setAccount("1234567890");
        request.setAmount(new BigDecimal("500000"));

        ResponseEntity<CorebankResponse> response = corebankService.getDebit(request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(ApiConstant.FAILURE);
    }

    @Test
    void getDebit_amountBoundaryBelow_returnsSuccess() {
        CorebankRequest request = new CorebankRequest();
        request.setAccount("9876543210");
        request.setAmount(new BigDecimal("1"));

        ResponseEntity<CorebankResponse> response = corebankService.getDebit(request);

        assertThat(response.getBody().getStatus()).isEqualTo(ApiConstant.SUCCESS);
    }

    @Test
    void getDebit_corebankReferenceHasCorrectFormat() {
        CorebankRequest request = new CorebankRequest();
        request.setAccount("1111111111");
        request.setAmount(new BigDecimal("100000"));

        ResponseEntity<CorebankResponse> response = corebankService.getDebit(request);

        String ref = response.getBody().getCorebankReference();
        assertThat(ref).isNotNull();
        assertThat(ref).startsWith("CB");
        String numericPart = ref.substring(2);
        assertThat(numericPart).hasSize(9);
        assertThat(Integer.parseInt(numericPart)).isBetween(100_000_000, 999_999_999);
    }

    @Test
    void getDebit_multipleCallsGenerateDifferentReferences() {
        CorebankRequest request = new CorebankRequest();
        request.setAccount("1234567890");
        request.setAmount(new BigDecimal("100000"));

        ResponseEntity<CorebankResponse> response1 = corebankService.getDebit(request);
        ResponseEntity<CorebankResponse> response2 = corebankService.getDebit(request);

        assertThat(response1.getBody().getCorebankReference())
                .isNotEqualTo(response2.getBody().getCorebankReference());
    }
}

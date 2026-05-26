package com.collage.payment_gateway.client;

import com.collage.payment_gateway.dto.BillerRequest;
import com.collage.payment_gateway.dto.BillerResponse;
import com.collage.payment_gateway.dto.CorebankRequest;
import com.collage.payment_gateway.dto.CorebankResponse;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

public class FallbackTest {

    @Test
    void billerAggregatorFallback_returnCircuitOpenStatus() {
        BillerAggregatorClientFallBack fallback = new BillerAggregatorClientFallBack();
        BillerRequest request = new BillerRequest();
        request.setOrderId("INV-001");
        request.setAmount(new BigDecimal("100000"));
        request.setPaymentMethod("VA");

        BillerResponse response = fallback.pay(request);

        assertThat(response).isNotNull();
        assertThat(response.getStatus()).isEqualTo("CIRCUIT_OPEN");
        assertThat(response.getBillerReference()).isNull();
    }

    @Test
    void coreBankFallback_returnCircuitOpenStatus() {
        CoreBankClientFallback fallback = new CoreBankClientFallback();
        CorebankRequest request = new CorebankRequest();
        request.setAccount("1234567890");
        request.setAmount(new BigDecimal("250000"));

        CorebankResponse response = fallback.debit(request);

        assertThat(response).isNotNull();
        assertThat(response.getStatus()).isEqualTo("CIRCUIT_OPEN");
        assertThat(response.getCorebankReference()).isNull();
    }
}

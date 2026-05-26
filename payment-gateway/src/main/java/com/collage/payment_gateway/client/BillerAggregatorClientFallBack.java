package com.collage.payment_gateway.client;


import com.collage.payment_gateway.dto.BillerRequest;
import com.collage.payment_gateway.dto.BillerResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class BillerAggregatorClientFallBack implements BillerAggregatorClient {

    @Override
    public BillerResponse pay(BillerRequest request) {
        log.warn("Circuit breaker triggered for Biller Aggregator pay. orderId={}, amount={}, paymentMethod={}",
                request.getOrderId(), request.getAmount(), request.getPaymentMethod());
        BillerResponse fallback = new BillerResponse();
        fallback.setStatus("CIRCUIT_OPEN");
        fallback.setBillerReference(null);
        return fallback;
    }
}

package com.collage.payment_gateway.client;

import com.collage.payment_gateway.dto.CorebankRequest;
import com.collage.payment_gateway.dto.CorebankResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class CoreBankClientFallback implements CoreBankClient {

    @Override
    public CorebankResponse debit(CorebankRequest request) {
        log.error("Circuit breaker triggered for Core Bank debit. account={}, amount={}",
                request.getAccount(), request.getAmount());
        CorebankResponse fallback = new CorebankResponse();
        fallback.setStatus("CIRCUIT_OPEN");
        fallback.setCorebankReference(null);
        return fallback;
    }
}
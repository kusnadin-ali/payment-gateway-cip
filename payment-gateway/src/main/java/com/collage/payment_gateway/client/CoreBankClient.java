package com.collage.payment_gateway.client;

import com.collage.payment_gateway.dto.CorebankRequest;
import com.collage.payment_gateway.dto.CorebankResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "core-bank",
        url = "${corebank.base-url}",
        fallback = CoreBankClientFallback.class
)
public interface CoreBankClient {

    @PostMapping("${corebank.debit-path:/api/debit}")
    CorebankResponse debit(@RequestBody CorebankRequest request);
}

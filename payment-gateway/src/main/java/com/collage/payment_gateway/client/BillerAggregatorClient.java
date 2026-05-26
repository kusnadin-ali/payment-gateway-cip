package com.collage.payment_gateway.client;

import com.collage.payment_gateway.dto.BillerRequest;
import com.collage.payment_gateway.dto.BillerResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "biller",
        url = "${biller.base-url}",
        fallback = BillerAggregatorClientFallBack.class
)
public interface BillerAggregatorClient {

    @PostMapping("${biller.pay-path:/api/biller/pay}")
    BillerResponse pay(@RequestBody BillerRequest request);
}

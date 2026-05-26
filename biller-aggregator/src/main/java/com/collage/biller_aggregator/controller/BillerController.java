package com.collage.biller_aggregator.controller;

import com.collage.biller_aggregator.dto.BillerRequest;
import com.collage.biller_aggregator.dto.BillerResponse;
import com.collage.biller_aggregator.service.BillerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/biller")
@RequiredArgsConstructor
public class BillerController {

    private final BillerService billerService;

    @PostMapping("/pay")
    public ResponseEntity<BillerResponse> pay(@Valid @RequestBody BillerRequest request) {
        return billerService.processPay(request);
    }
}

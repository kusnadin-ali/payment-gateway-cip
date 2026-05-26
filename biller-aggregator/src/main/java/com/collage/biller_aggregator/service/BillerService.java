package com.collage.biller_aggregator.service;

import com.collage.biller_aggregator.dto.BillerRequest;
import com.collage.biller_aggregator.dto.BillerResponse;
import org.springframework.http.ResponseEntity;

public interface BillerService {
    ResponseEntity<BillerResponse> processPay(BillerRequest request);
}

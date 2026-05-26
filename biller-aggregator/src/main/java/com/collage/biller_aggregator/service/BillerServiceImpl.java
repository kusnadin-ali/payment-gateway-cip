package com.collage.biller_aggregator.service;

import com.collage.biller_aggregator.dto.BillerRequest;
import com.collage.biller_aggregator.dto.BillerResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class BillerServiceImpl implements BillerService {
    @Override
    public ResponseEntity<BillerResponse> processPay(BillerRequest request) {
        BillerResponse billerResponse = new BillerResponse();
        billerResponse.setBillerReference(generateBillerReference());
        billerResponse.setStatus("SUCCESS");
        return ResponseEntity.ok(billerResponse);
    }

    private String generateBillerReference() {
        Random random = new Random();
        int min = 100_000_000;
        int max = 999_999_999;
        int randomNumber = min + random.nextInt(max - min + 1);
        return "BILLER" + String.valueOf(randomNumber);
    }
}

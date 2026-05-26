package com.collage.core_banking.service;

import com.collage.core_banking.constant.ApiConstant;
import com.collage.core_banking.dto.CorebankRequest;
import com.collage.core_banking.dto.CorebankResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Random;

@Service
public class CorebankServiceImpl implements CorebankService {
    private final BigDecimal currentBalance = new BigDecimal("300000");
    @Override
    public ResponseEntity<CorebankResponse> getDebit(CorebankRequest request) {
        CorebankResponse response = new CorebankResponse();
        response.setCorebankReference(generateCorebankReference());
        //mock scenario current balance IDR 300.000
        if (request.getAmount().compareTo(currentBalance) < 0) {
            response.setStatus(ApiConstant.SUCCESS);
        } else {
            response.setStatus(ApiConstant.FAILURE);
        }

        return ResponseEntity.ok(response);
    }

    private String generateCorebankReference() {
        Random random = new Random();
        int min = 100_000_000;
        int max = 999_999_999;
        int randomNumber = min + random.nextInt(max - min + 1);
        return "CB" + String.valueOf(randomNumber);
    }
}

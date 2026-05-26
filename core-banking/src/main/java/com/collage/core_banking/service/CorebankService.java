package com.collage.core_banking.service;

import com.collage.core_banking.dto.CorebankRequest;
import com.collage.core_banking.dto.CorebankResponse;
import org.springframework.http.ResponseEntity;

public interface CorebankService {
    ResponseEntity<CorebankResponse> getDebit(CorebankRequest request);
}

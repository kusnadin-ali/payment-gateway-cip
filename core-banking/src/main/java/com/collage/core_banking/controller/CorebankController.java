package com.collage.core_banking.controller;

import com.collage.core_banking.dto.CorebankRequest;
import com.collage.core_banking.dto.CorebankResponse;
import com.collage.core_banking.service.CorebankService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/corebank")
@RequiredArgsConstructor
public class CorebankController {

    private final CorebankService corebankService;

    @PostMapping("/debit")
    public ResponseEntity<CorebankResponse> debit(@Valid @RequestBody CorebankRequest request) {
        return corebankService.getDebit(request);
    }
}

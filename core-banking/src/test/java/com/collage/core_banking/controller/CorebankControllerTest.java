package com.collage.core_banking.controller;

import com.collage.core_banking.dto.CorebankRequest;
import com.collage.core_banking.dto.CorebankResponse;
import com.collage.core_banking.service.CorebankService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CorebankController.class)
class CorebankControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CorebankService corebankService;

    @Test
    void debit_validRequest_returnsOk() throws Exception {
        CorebankResponse response = new CorebankResponse();
        response.setStatus("SUCCESS");
        response.setCorebankReference("CB123456789");

        when(corebankService.getDebit(any(CorebankRequest.class)))
                .thenReturn(ResponseEntity.ok(response));

        CorebankRequest request = new CorebankRequest();
        request.setAccount("1234567890");
        request.setAmount(new BigDecimal("150000"));

        mockMvc.perform(post("/api/corebank/debit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.corebankReference").value("CB123456789"));
    }

    @Test
    void debit_insufficientBalance_returnsFailureStatus() throws Exception {
        CorebankResponse response = new CorebankResponse();
        response.setStatus("FAILURE");
        response.setCorebankReference("CB987654321");

        when(corebankService.getDebit(any(CorebankRequest.class)))
                .thenReturn(ResponseEntity.ok(response));

        CorebankRequest request = new CorebankRequest();
        request.setAccount("1234567890");
        request.setAmount(new BigDecimal("500000"));

        mockMvc.perform(post("/api/corebank/debit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FAILURE"));
    }

    @Test
    void debit_missingAccount_returns400() throws Exception {
        String json = """
                {
                  "amount": 150000
                }
                """;

        mockMvc.perform(post("/api/corebank/debit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void debit_missingAmount_returns400() throws Exception {
        String json = """
                {
                  "account": "1234567890"
                }
                """;

        mockMvc.perform(post("/api/corebank/debit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void debit_emptyAccount_returns400() throws Exception {
        String json = """
                {
                  "account": "",
                  "amount": 150000
                }
                """;

        mockMvc.perform(post("/api/corebank/debit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }
}

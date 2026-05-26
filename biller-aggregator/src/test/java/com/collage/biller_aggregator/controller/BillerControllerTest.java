package com.collage.biller_aggregator.controller;

import com.collage.biller_aggregator.dto.BillerRequest;
import com.collage.biller_aggregator.dto.BillerResponse;
import com.collage.biller_aggregator.service.BillerService;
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

@WebMvcTest(BillerController.class)
class BillerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private BillerService billerService;

    @Test
    void pay_validRequest_returnsOk() throws Exception {
        BillerResponse billerResponse = new BillerResponse();
        billerResponse.setStatus("SUCCESS");
        billerResponse.setBillerReference("BILLER123456789");

        when(billerService.processPay(any(BillerRequest.class)))
                .thenReturn(ResponseEntity.ok(billerResponse));

        BillerRequest request = new BillerRequest();
        request.setOrderId("INV-001");
        request.setAmount(new BigDecimal("150000"));
        request.setPaymentMethod("VA");

        mockMvc.perform(post("/api/biller/pay")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.billerReference").value("BILLER123456789"));
    }

    @Test
    void pay_missingOrderId_returns400() throws Exception {
        String json = """
                {
                  "amount": 150000,
                  "paymentMethod": "VA"
                }
                """;

        mockMvc.perform(post("/api/biller/pay")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void pay_emptyOrderId_returns400() throws Exception {
        String json = """
                {
                  "orderId": "",
                  "amount": 150000,
                  "paymentMethod": "VA"
                }
                """;

        mockMvc.perform(post("/api/biller/pay")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void pay_missingAmount_returns400() throws Exception {
        String json = """
                {
                  "orderId": "INV-001",
                  "paymentMethod": "VA"
                }
                """;

        mockMvc.perform(post("/api/biller/pay")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void pay_missingPaymentMethod_returns400() throws Exception {
        String json = """
                {
                  "orderId": "INV-001",
                  "amount": 150000
                }
                """;

        mockMvc.perform(post("/api/biller/pay")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void pay_emptyPaymentMethod_returns400() throws Exception {
        String json = """
                {
                  "orderId": "INV-001",
                  "amount": 150000,
                  "paymentMethod": ""
                }
                """;

        mockMvc.perform(post("/api/biller/pay")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }
}

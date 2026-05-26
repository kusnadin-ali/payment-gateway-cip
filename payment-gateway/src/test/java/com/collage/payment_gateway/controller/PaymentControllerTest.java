package com.collage.payment_gateway.controller;

import com.collage.payment_gateway.dto.CommonResponseDTO;
import com.collage.payment_gateway.service.payment.PaymentService;
import com.collage.payment_gateway.util.ResponseUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = PaymentController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                UserDetailsServiceAutoConfiguration.class
        }
)
public class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PaymentService paymentService;

    private static final String VALID_PAYMENT_JSON = """
            {
              "orderId": "INV-001",
              "channel": "MOBILE_BANKING",
              "amount": 150000,
              "currency": "IDR",
              "paymentMethod": "VIRTUAL_ACCOUNT",
              "accountNumber": "1234567890"
            }
            """;

    @Test
    void create_successfulPayment_returns200WithData() throws Exception {
        CommonResponseDTO dto = new CommonResponseDTO();
        dto.setTransactionId("TX1");
        dto.setOrderId("INV-001");
        dto.setStatus("SUCCESS");
        dto.setCorebankReference("CB123");
        dto.setBillerReference("BILLER456");

        when(paymentService.processPayment(any())).thenReturn(ResponseUtil.success(dto));

        mockMvc.perform(post("/api/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_PAYMENT_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transactionId").value("TX1"))
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    void create_serviceReturnsError_returnsErrorStatus() throws Exception {
        when(paymentService.processPayment(any()))
                .thenReturn(ResponseUtil.error("Duplicate orderId: INV-001", HttpStatus.INTERNAL_SERVER_ERROR));

        mockMvc.perform(post("/api/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_PAYMENT_JSON))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void create_invalidRequest_missingOrderId_returns400() throws Exception {
        String invalidJson = """
                {
                  "channel": "MOBILE_BANKING",
                  "amount": 150000,
                  "paymentMethod": "VIRTUAL_ACCOUNT",
                  "accountNumber": "1234567890"
                }
                """;

        mockMvc.perform(post("/api/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_invalidRequest_amountZero_returns400() throws Exception {
        String invalidJson = """
                {
                  "orderId": "INV-001",
                  "channel": "MOBILE_BANKING",
                  "amount": 0,
                  "paymentMethod": "VIRTUAL_ACCOUNT",
                  "accountNumber": "1234567890"
                }
                """;

        mockMvc.perform(post("/api/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getStatus_transactionFound_returns200() throws Exception {
        CommonResponseDTO dto = new CommonResponseDTO();
        dto.setTransactionId("TX10");
        dto.setOrderId("INV-010");
        dto.setStatus("SUCCESS");

        when(paymentService.getTransactionStatus("TX10")).thenReturn(ResponseUtil.success(dto));

        mockMvc.perform(get("/api/payments/TX10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transactionId").value("TX10"))
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    void getStatus_transactionNotFound_returns404() throws Exception {
        when(paymentService.getTransactionStatus("TX999"))
                .thenReturn(ResponseUtil.error("Transaction Not Found", HttpStatus.NOT_FOUND));

        mockMvc.perform(get("/api/payments/TX999"))
                .andExpect(status().isNotFound());
    }
}

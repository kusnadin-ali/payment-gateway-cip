package com.collage.payment_gateway.dto;

import com.collage.payment_gateway.constant.ApiConstant.ErrorResponseMessage;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PaymentRequest {
    @NotBlank(message = ErrorResponseMessage.FIELD_IS_REQUIRED)
    @NotNull(message = ErrorResponseMessage.FIELD_IS_REQUIRED)
    String orderId;

    @NotNull(message = ErrorResponseMessage.FIELD_IS_REQUIRED)
    ChannelType channel;

    @NotNull(message = ErrorResponseMessage.FIELD_IS_REQUIRED)
    @DecimalMin(value = "1", inclusive = true, message = ErrorResponseMessage.AMOUNT_MIN)
    BigDecimal amount;

    @NotNull(message = ErrorResponseMessage.FIELD_IS_REQUIRED)
    CurrencyType currency;

    @NotNull(message = ErrorResponseMessage.FIELD_IS_REQUIRED)
    PaymentMethodType paymentMethod;

    public enum CurrencyType {
        IDR
    }

    public enum PaymentMethodType {
        VIRTUAL_ACCOUNT
    }

    public enum ChannelType {
        MOBILE_BANKING,
        INTERNET_BANKING,
        ATM
    }
}



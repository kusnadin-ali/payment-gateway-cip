package com.collage.payment_gateway.dto;

import com.collage.payment_gateway.constant.ApiConstant.ErrorResponseMessage;
import com.collage.payment_gateway.enums.ChannelType;
import com.collage.payment_gateway.enums.CurrencyType;
import com.collage.payment_gateway.enums.PaymentMethodType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PaymentRequest {
    @NotBlank(message = ErrorResponseMessage.FIELD_IS_REQUIRED)
    @NotNull(message = ErrorResponseMessage.FIELD_IS_REQUIRED)
    @Schema(example = "INV-12345")
    String orderId;

    @NotNull(message = ErrorResponseMessage.FIELD_IS_REQUIRED)
    @Schema(example = "MOBILE_BANKING")
    ChannelType channel;

    @NotNull(message = ErrorResponseMessage.FIELD_IS_REQUIRED)
    @DecimalMin(value = "1", inclusive = true, message = ErrorResponseMessage.AMOUNT_MIN)
    @Schema(example = "250000")
    BigDecimal amount;

    @NotNull(message = ErrorResponseMessage.FIELD_IS_REQUIRED)
    @Schema(example = "IDR")
    CurrencyType currency;

    @NotNull(message = ErrorResponseMessage.FIELD_IS_REQUIRED)
    @Schema(example = "VIRTUAL_ACCOUNT")
    PaymentMethodType paymentMethod;

    //Additional Field Accountnumber because need for request to core bank
    @NotNull(message = ErrorResponseMessage.FIELD_IS_REQUIRED)
    @NotBlank(message = ErrorResponseMessage.FIELD_IS_REQUIRED)
    @Schema(example = "1234567890")
    String accountNumber;
}



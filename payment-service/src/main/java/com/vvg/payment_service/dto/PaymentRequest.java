package com.vvg.payment_service.dto;


import com.vvg.payment_service.enums.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record PaymentRequest(
            @NotNull
            Long orderId,

            @NotNull
            Long userId,

            @NotNull
            @DecimalMin("0.01")
            BigDecimal amount,

            @NotNull
            PaymentMethod paymentMethod

    ) {
    }


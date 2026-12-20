package com.vvg.order_service.dto.response;

import java.math.BigDecimal;

public record OrderItemResponse(

        Long productId,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal
) {
}

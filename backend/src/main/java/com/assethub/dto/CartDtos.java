package com.assethub.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public class CartDtos {

    public record AddCartRequest(
            @NotNull(message = "素材不能为空")
            Long assetId,
            @Min(value = 1, message = "数量至少为1")
            Integer quantity
    ) {}

    public record UpdateCartRequest(
            @NotNull(message = "购物车项不能为空")
            Long cartItemId,
            @Min(value = 1, message = "数量至少为1")
            Integer quantity
    ) {}

    public record CartItemResponse(
            Long cartItemId,
            Long assetId,
            String title,
            String coverImage,
            BigDecimal price,
            Integer quantity,
            BigDecimal subtotal
    ) {}

    public record CartResponse(List<CartItemResponse> items, BigDecimal totalAmount) {}
}


package com.assethub.dto;

import com.assethub.domain.enums.OrderStatus;
import com.assethub.domain.enums.PaymentStatus;
import com.assethub.domain.enums.RefundStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderDtos {

    public record CreateOrderRequest(List<Long> cartItemIds) {}

    public record OrderItemResponse(
            Long orderItemId,
            Long assetId,
            String title,
            String coverImage,
            BigDecimal price,
            Integer quantity
    ) {}

    public record OrderResponse(
            Long id,
            String orderNo,
            OrderStatus orderStatus,
            PaymentStatus paymentStatus,
            RefundStatus refundStatus,
            Long refundRecordId,
            BigDecimal totalAmount,
            List<OrderItemResponse> items,
            LocalDateTime createdAt
    ) {}

    public record RefundRequest(
            @NotNull(message = "订单不能为空")
            Long orderId,
            @NotBlank(message = "退款原因不能为空")
            String reason
    ) {}

    public record RefundReviewRequest(
            @NotNull(message = "退款记录不能为空")
            Long refundRecordId,
            @NotNull(message = "处理结果不能为空")
            Boolean approved,
            @NotBlank(message = "处理意见不能为空")
            String reply
    ) {}
}

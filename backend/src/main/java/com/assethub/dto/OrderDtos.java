package com.assethub.dto;

import com.assethub.domain.enums.OrderStatus;
import com.assethub.domain.enums.PaymentStatus;
import com.assethub.domain.enums.RefundStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderDtos {

    public record CreateOrderRequest(
            List<Long> cartItemIds,
            Long assetId,
            @Positive(message = "购买数量必须大于0")
            Integer quantity
    ) {}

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

    public record PurchaseRecordResponse(
            Long orderId,
            Long orderItemId,
            String orderNo,
            Long assetId,
            String title,
            String coverImage,
            Integer quantity,
            BigDecimal unitPrice,
            BigDecimal totalAmount,
            RefundStatus refundStatus,
            LocalDateTime paidAt
    ) {}

    public record SalesRecordResponse(
            Long orderId,
            Long orderItemId,
            String orderNo,
            Long assetId,
            String title,
            String coverImage,
            String buyerName,
            Integer quantity,
            BigDecimal unitPrice,
            BigDecimal totalAmount,
            BigDecimal sellerIncome,
            RefundStatus refundStatus,
            LocalDateTime paidAt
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

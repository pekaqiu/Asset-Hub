package com.assethub.service;

import com.assethub.common.BusinessException;
import com.assethub.domain.enums.AssetStatus;
import com.assethub.domain.enums.BalanceChangeType;
import com.assethub.domain.enums.OrderStatus;
import com.assethub.domain.enums.PaymentStatus;
import com.assethub.domain.enums.RefundStatus;
import com.assethub.domain.enums.UserRole;
import com.assethub.domain.model.Asset;
import com.assethub.domain.model.CartItem;
import com.assethub.domain.model.DownloadRecord;
import com.assethub.domain.model.Order;
import com.assethub.domain.model.OrderItem;
import com.assethub.domain.model.PaymentRecord;
import com.assethub.domain.model.RefundRecord;
import com.assethub.domain.model.User;
import com.assethub.dto.OrderDtos;
import com.assethub.repository.AssetRepository;
import com.assethub.repository.CartItemRepository;
import com.assethub.repository.DownloadRecordRepository;
import com.assethub.repository.OrderItemRepository;
import com.assethub.repository.OrderRepository;
import com.assethub.repository.PaymentRecordRepository;
import com.assethub.repository.RefundRecordRepository;
import com.assethub.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private static final String BUYOUT_LICENSE_NAME = "买断授权";

    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRecordRepository paymentRecordRepository;
    private final DownloadRecordRepository downloadRecordRepository;
    private final RefundRecordRepository refundRecordRepository;
    private final AssetRepository assetRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final BalanceLedgerService balanceLedgerService;

    @Transactional
    public OrderDtos.OrderResponse create(OrderDtos.CreateOrderRequest request) {
        User user = currentUserService.requireCurrentUser();
        boolean hasDirectBuy = request.assetId() != null;
        boolean hasCartSelection = request.cartItemIds() != null && !request.cartItemIds().isEmpty();
        boolean useFullCart = !hasDirectBuy && !hasCartSelection;

        if (hasDirectBuy && hasCartSelection) {
            throw new BusinessException("购物车结算与直购不能同时提交");
        }

        Order order = new Order();
        order.setBuyer(user);
        order.setOrderNo("ORD" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase());

        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> items = new ArrayList<>();

        if (hasDirectBuy) {
            int quantity = request.quantity() == null ? 1 : request.quantity();
            Asset asset = assetRepository.findById(request.assetId())
                    .orElseThrow(() -> new BusinessException("素材不存在"));
            validatePayableAsset(asset);
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setAsset(asset);
            orderItem.setQuantity(quantity);
            orderItem.setPrice(asset.getPrice());
            items.add(orderItem);
            total = total.add(asset.getPrice().multiply(BigDecimal.valueOf(quantity)));
        } else {
            List<CartItem> sourceItems;
            if (useFullCart) {
                sourceItems = cartItemRepository.findByUserOrderByCreatedAtDesc(user);
            } else {
                sourceItems = request.cartItemIds().stream()
                        .map(id -> cartItemRepository.findById(id)
                                .orElseThrow(() -> new BusinessException("购物车项不存在")))
                        .filter(item -> item.getUser().getId().equals(user.getId()))
                        .toList();
            }
            if (sourceItems.isEmpty()) {
                throw new BusinessException("购物车为空");
            }
            for (CartItem cartItem : sourceItems) {
                Asset asset = assetRepository.findById(cartItem.getAsset().getId())
                        .orElseThrow(() -> new BusinessException("素材不存在"));
                validatePayableAsset(asset);
                OrderItem orderItem = new OrderItem();
                orderItem.setOrder(order);
                orderItem.setAsset(asset);
                orderItem.setQuantity(cartItem.getQuantity());
                orderItem.setPrice(asset.getPrice());
                items.add(orderItem);
                total = total.add(asset.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
            }
            sourceItems.forEach(cartItemRepository::delete);
        }

        order.setTotalAmount(total);
        order.setItems(items);
        Order saved = orderRepository.save(order);
        return toResponse(saved);
    }

    public List<OrderDtos.OrderResponse> myOrders() {
        User user = currentUserService.requireCurrentUser();
        return orderRepository.findByBuyerOrderByCreatedAtDesc(user).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<OrderDtos.PurchaseRecordResponse> myPurchaseRecords() {
        User user = currentUserService.requireCurrentUser();
        return orderItemRepository.findPaidByBuyer(user).stream()
                .map(this::toPurchaseRecord)
                .toList();
    }

    public List<OrderDtos.SalesRecordResponse> mySalesRecords() {
        User seller = currentUserService.requireCurrentUser();
        if (seller.getRole() == UserRole.USER) {
            throw new BusinessException(403, "无权查看出售记录");
        }
        return orderItemRepository.findPaidBySeller(seller).stream()
                .map(this::toSalesRecord)
                .toList();
    }

    @Transactional
    public OrderDtos.OrderResponse pay(Long orderId) {
        User user = currentUserService.requireCurrentUser();
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("订单不存在"));
        if (!order.getBuyer().getId().equals(user.getId())) {
            throw new BusinessException(403, "不能支付他人订单");
        }
        if (order.getPaymentStatus() == PaymentStatus.SUCCESS) {
            throw new BusinessException("订单已支付");
        }

        List<Asset> lockedAssets = new ArrayList<>();
        for (OrderItem item : order.getItems()) {
            Asset lockedAsset = assetRepository.findLockedById(item.getAsset().getId())
                    .orElseThrow(() -> new BusinessException("素材不存在"));
            validatePayableAsset(lockedAsset);
            lockedAssets.add(lockedAsset);
        }

        PaymentRecord record = new PaymentRecord();
        record.setOrder(order);
        record.setAmount(order.getTotalAmount());
        if (user.getBalance().compareTo(order.getTotalAmount()) < 0) {
            record.setStatus(PaymentStatus.FAILED);
            record.setRemark("余额不足");
            paymentRecordRepository.save(record);
            throw new BusinessException("余额不足，请调整测试账户余额后重试");
        }

        user.setBalance(user.getBalance().subtract(order.getTotalAmount()));
        userRepository.save(user);
        balanceLedgerService.record(
                user,
                BalanceChangeType.PURCHASE_DEBIT,
                order.getTotalAmount().negate(),
                user.getBalance(),
                order,
                "购买素材扣款"
        );

        order.setOrderStatus(OrderStatus.PAID);
        order.setPaymentStatus(PaymentStatus.SUCCESS);
        orderRepository.save(order);

        record.setStatus(PaymentStatus.SUCCESS);
        record.setRemark("站内模拟支付成功");
        paymentRecordRepository.save(record);

        for (Asset asset : lockedAssets) {
            if (isBuyoutAsset(asset)) {
                asset.setStatus(AssetStatus.UNLISTED);
                assetRepository.save(asset);
            }
        }
        return toResponse(order);
    }

    @Transactional
    public void requestRefund(OrderDtos.RefundRequest request) {
        User user = currentUserService.requireCurrentUser();
        Order order = orderRepository.findById(request.orderId())
                .orElseThrow(() -> new BusinessException("订单不存在"));
        if (!order.getBuyer().getId().equals(user.getId())) {
            throw new BusinessException(403, "不能申请他人订单退款");
        }
        if (order.getPaymentStatus() != PaymentStatus.SUCCESS) {
            throw new BusinessException("未支付订单不能退款");
        }
        RefundRecord record = refundRecordRepository.findByOrder(order).orElseGet(RefundRecord::new);
        record.setOrder(order);
        record.setApplicant(user);
        record.setStatus(RefundStatus.REQUESTED);
        record.setReason(request.reason());
        refundRecordRepository.save(record);
        order.setRefundStatus(RefundStatus.REQUESTED);
        order.setOrderStatus(OrderStatus.REFUNDING);
        orderRepository.save(order);
    }

    @Transactional
    public void reviewRefund(OrderDtos.RefundReviewRequest request) {
        User admin = currentUserService.requireCurrentUser();
        if (admin.getRole() != UserRole.ADMIN) {
            throw new BusinessException(403, "无权处理退款");
        }
        RefundRecord record = refundRecordRepository.findById(request.refundRecordId())
                .orElseThrow(() -> new BusinessException("退款记录不存在"));
        Order order = record.getOrder();
        record.setReply(request.reply());
        if (Boolean.TRUE.equals(request.approved())) {
            record.setStatus(RefundStatus.APPROVED);
            order.setRefundStatus(RefundStatus.APPROVED);
            order.setOrderStatus(OrderStatus.REFUNDED);
            User buyer = order.getBuyer();
            buyer.setBalance(buyer.getBalance().add(order.getTotalAmount()));
            userRepository.save(buyer);
            balanceLedgerService.record(
                    buyer,
                    BalanceChangeType.REFUND_CREDIT,
                    order.getTotalAmount(),
                    buyer.getBalance(),
                    order,
                    "退款返还余额"
            );
        } else {
            record.setStatus(RefundStatus.REJECTED);
            order.setRefundStatus(RefundStatus.REJECTED);
            order.setOrderStatus(OrderStatus.PAID);
        }
        refundRecordRepository.save(record);
        orderRepository.save(order);
    }

    @Transactional
    public Asset download(Long assetId) {
        User user = currentUserService.requireCurrentUser();
        Asset asset = assetRepository.findById(assetId)
                .orElseThrow(() -> new BusinessException("素材不存在"));
        if (!orderItemRepository.existsPaidOrderItem(user, asset)) {
            throw new BusinessException(403, "请先购买后下载");
        }
        OrderItem orderItem = orderItemRepository.findByBuyer(user).stream()
                .filter(item -> item.getAsset().getId().equals(assetId))
                .filter(item -> item.getOrder().getPaymentStatus() == PaymentStatus.SUCCESS)
                .findFirst()
                .orElseThrow(() -> new BusinessException(403, "没有下载权限"));
        DownloadRecord record = new DownloadRecord();
        record.setUser(user);
        record.setAsset(asset);
        record.setOrderItem(orderItem);
        downloadRecordRepository.save(record);
        return asset;
    }

    public List<OrderDtos.OrderItemResponse> myDownloads() {
        User user = currentUserService.requireCurrentUser();
        return orderItemRepository.findByBuyer(user).stream()
                .filter(item -> item.getOrder().getPaymentStatus() == PaymentStatus.SUCCESS)
                .map(item -> new OrderDtos.OrderItemResponse(
                        item.getId(),
                        item.getAsset().getId(),
                        item.getAsset().getTitle(),
                        item.getAsset().getCoverImage(),
                        item.getPrice(),
                        item.getQuantity()))
                .toList();
    }

    public List<OrderDtos.OrderResponse> allOrders() {
        User admin = currentUserService.requireCurrentUser();
        if (admin.getRole() != UserRole.ADMIN) {
            throw new BusinessException(403, "无权查看订单");
        }
        return orderRepository.findAll().stream().map(this::toResponse).toList();
    }

    public OrderDtos.OrderResponse toResponse(Order order) {
        Long refundRecordId = refundRecordRepository.findByOrder(order)
                .map(RefundRecord::getId)
                .orElse(null);
        return new OrderDtos.OrderResponse(
                order.getId(),
                order.getOrderNo(),
                order.getOrderStatus(),
                order.getPaymentStatus(),
                order.getRefundStatus(),
                refundRecordId,
                order.getTotalAmount(),
                order.getItems().stream()
                        .map(item -> new OrderDtos.OrderItemResponse(
                                item.getId(),
                                item.getAsset().getId(),
                                item.getAsset().getTitle(),
                                item.getAsset().getCoverImage(),
                                item.getPrice(),
                                item.getQuantity()))
                        .toList(),
                order.getCreatedAt()
        );
    }

    private OrderDtos.PurchaseRecordResponse toPurchaseRecord(OrderItem item) {
        BigDecimal totalAmount = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
        return new OrderDtos.PurchaseRecordResponse(
                item.getOrder().getId(),
                item.getId(),
                item.getOrder().getOrderNo(),
                item.getAsset().getId(),
                item.getAsset().getTitle(),
                item.getAsset().getCoverImage(),
                item.getQuantity(),
                item.getPrice(),
                totalAmount,
                item.getOrder().getRefundStatus(),
                item.getOrder().getCreatedAt()
        );
    }

    private OrderDtos.SalesRecordResponse toSalesRecord(OrderItem item) {
        BigDecimal totalAmount = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
        return new OrderDtos.SalesRecordResponse(
                item.getOrder().getId(),
                item.getId(),
                item.getOrder().getOrderNo(),
                item.getAsset().getId(),
                item.getAsset().getTitle(),
                item.getAsset().getCoverImage(),
                item.getOrder().getBuyer().getDisplayName(),
                item.getQuantity(),
                item.getPrice(),
                totalAmount,
                totalAmount,
                item.getOrder().getRefundStatus(),
                item.getOrder().getCreatedAt()
        );
    }

    private void validatePayableAsset(Asset asset) {
        if (Boolean.TRUE.equals(asset.getDeleted()) || asset.getStatus() != AssetStatus.LISTED) {
            throw new BusinessException("素材已下架或不可购买，请刷新后重试");
        }
    }

    private boolean isBuyoutAsset(Asset asset) {
        return asset.getLicenseType() != null
                && BUYOUT_LICENSE_NAME.equals(asset.getLicenseType().getName());
    }
}

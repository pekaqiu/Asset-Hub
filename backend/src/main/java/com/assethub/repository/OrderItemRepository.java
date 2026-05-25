package com.assethub.repository;

import com.assethub.domain.model.Asset;
import com.assethub.domain.model.OrderItem;
import com.assethub.domain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    interface AssetSalesView {
        Long getAssetId();
        Long getSoldCount();
    }

    @Query("""
            select oi from OrderItem oi
            where oi.order.buyer = :buyer
            order by oi.createdAt desc
            """)
    List<OrderItem> findByBuyer(User buyer);

    @Query("""
            select count(oi) > 0 from OrderItem oi
            where oi.order.buyer = :buyer
              and oi.asset = :asset
              and oi.order.paymentStatus = com.assethub.domain.enums.PaymentStatus.SUCCESS
            """)
    boolean existsPaidOrderItem(User buyer, Asset asset);

    @Query("""
            select oi from OrderItem oi
            where oi.order.buyer = :buyer
              and oi.order.paymentStatus = com.assethub.domain.enums.PaymentStatus.SUCCESS
            order by oi.order.createdAt desc, oi.id desc
            """)
    List<OrderItem> findPaidByBuyer(User buyer);

    @Query("""
            select oi from OrderItem oi
            where oi.asset.seller = :seller
              and oi.order.paymentStatus = com.assethub.domain.enums.PaymentStatus.SUCCESS
            order by oi.order.createdAt desc, oi.id desc
            """)
    List<OrderItem> findPaidBySeller(User seller);

    @Query("""
            select oi.asset.id as assetId, coalesce(sum(oi.quantity), 0) as soldCount
            from OrderItem oi
            where oi.order.paymentStatus = com.assethub.domain.enums.PaymentStatus.SUCCESS
            group by oi.asset.id
            order by coalesce(sum(oi.quantity), 0) desc, max(oi.createdAt) desc
            """)
    List<AssetSalesView> summarizePaidSales();
}

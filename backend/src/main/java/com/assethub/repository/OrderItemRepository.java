package com.assethub.repository;

import com.assethub.domain.model.Asset;
import com.assethub.domain.model.OrderItem;
import com.assethub.domain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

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
}


package com.assethub.repository;

import com.assethub.domain.model.Order;
import com.assethub.domain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByBuyerOrderByCreatedAtDesc(User buyer);
    boolean existsByBuyer(User buyer);
    Optional<Order> findByOrderNo(String orderNo);
}

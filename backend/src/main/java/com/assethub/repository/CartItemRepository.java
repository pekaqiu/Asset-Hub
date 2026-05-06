package com.assethub.repository;

import com.assethub.domain.model.Asset;
import com.assethub.domain.model.CartItem;
import com.assethub.domain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUserOrderByCreatedAtDesc(User user);
    Optional<CartItem> findByUserAndAsset(User user, Asset asset);
    boolean existsByUser(User user);
    void deleteByUser(User user);
}

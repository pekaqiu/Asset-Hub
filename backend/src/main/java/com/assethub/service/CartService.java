package com.assethub.service;

import com.assethub.common.BusinessException;
import com.assethub.domain.enums.AssetStatus;
import com.assethub.domain.model.Asset;
import com.assethub.domain.model.CartItem;
import com.assethub.domain.model.User;
import com.assethub.dto.CartDtos;
import com.assethub.repository.AssetRepository;
import com.assethub.repository.CartItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final AssetRepository assetRepository;
    private final CurrentUserService currentUserService;

    public CartDtos.CartResponse myCart() {
        User user = currentUserService.requireCurrentUser();
        return toCartResponse(cartItemRepository.findByUserOrderByCreatedAtDesc(user));
    }

    @Transactional
    public CartDtos.CartResponse add(CartDtos.AddCartRequest request) {
        User user = currentUserService.requireCurrentUser();
        Asset asset = assetRepository.findById(request.assetId())
                .orElseThrow(() -> new BusinessException("素材不存在"));
        if (asset.getStatus() != AssetStatus.LISTED || asset.getDeleted()) {
            throw new BusinessException("素材未上架，不能购买");
        }
        CartItem item = cartItemRepository.findByUserAndAsset(user, asset).orElseGet(CartItem::new);
        item.setUser(user);
        item.setAsset(asset);
        item.setQuantity(item.getQuantity() == null ? request.quantity() : item.getQuantity() + request.quantity());
        cartItemRepository.save(item);
        return myCart();
    }

    @Transactional
    public CartDtos.CartResponse update(CartDtos.UpdateCartRequest request) {
        User user = currentUserService.requireCurrentUser();
        CartItem item = cartItemRepository.findById(request.cartItemId())
                .orElseThrow(() -> new BusinessException("购物车项不存在"));
        if (!item.getUser().getId().equals(user.getId())) {
            throw new BusinessException(403, "不能修改他人购物车");
        }
        item.setQuantity(request.quantity());
        cartItemRepository.save(item);
        return myCart();
    }

    @Transactional
    public void remove(Long cartItemId) {
        User user = currentUserService.requireCurrentUser();
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new BusinessException("购物车项不存在"));
        if (!item.getUser().getId().equals(user.getId())) {
            throw new BusinessException(403, "不能删除他人购物车");
        }
        cartItemRepository.delete(item);
    }

    public CartDtos.CartResponse toCartResponse(List<CartItem> items) {
        List<CartDtos.CartItemResponse> responseItems = items.stream().map(item -> {
            BigDecimal subtotal = item.getAsset().getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            return new CartDtos.CartItemResponse(
                    item.getId(),
                    item.getAsset().getId(),
                    item.getAsset().getTitle(),
                    item.getAsset().getCoverImage(),
                    item.getAsset().getPrice(),
                    item.getQuantity(),
                    subtotal
            );
        }).toList();
        BigDecimal total = responseItems.stream()
                .map(CartDtos.CartItemResponse::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartDtos.CartResponse(responseItems, total);
    }
}


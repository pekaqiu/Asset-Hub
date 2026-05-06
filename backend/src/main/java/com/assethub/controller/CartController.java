package com.assethub.controller;

import com.assethub.common.ApiResponse;
import com.assethub.dto.CartDtos;
import com.assethub.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ApiResponse<CartDtos.CartResponse> myCart() {
        return ApiResponse.ok(cartService.myCart());
    }

    @PostMapping
    public ApiResponse<CartDtos.CartResponse> add(@Valid @RequestBody CartDtos.AddCartRequest request) {
        return ApiResponse.ok(cartService.add(request));
    }

    @PutMapping
    public ApiResponse<CartDtos.CartResponse> update(@Valid @RequestBody CartDtos.UpdateCartRequest request) {
        return ApiResponse.ok(cartService.update(request));
    }

    @DeleteMapping("/{cartItemId}")
    public ApiResponse<Void> remove(@PathVariable Long cartItemId) {
        cartService.remove(cartItemId);
        return ApiResponse.okMessage("删除成功");
    }
}


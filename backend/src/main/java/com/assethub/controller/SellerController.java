package com.assethub.controller;

import com.assethub.common.ApiResponse;
import com.assethub.dto.AssetDtos;
import com.assethub.dto.OrderDtos;
import com.assethub.service.AssetService;
import com.assethub.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/seller")
public class SellerController {

    private final AssetService assetService;
    private final OrderService orderService;

    @GetMapping("/assets")
    public ApiResponse<List<AssetDtos.AssetSummaryResponse>> myAssets() {
        return ApiResponse.ok(assetService.myAssets());
    }

    @GetMapping("/sales-records")
    public ApiResponse<List<OrderDtos.SalesRecordResponse>> salesRecords() {
        return ApiResponse.ok(orderService.mySalesRecords());
    }

    @PostMapping("/assets")
    public ApiResponse<AssetDtos.AssetDetailResponse> create(@Valid @RequestBody AssetDtos.AssetUpsertRequest request) {
        return ApiResponse.ok("提交审核成功", assetService.createOrUpdate(null, request));
    }

    @PutMapping("/assets/{id}")
    public ApiResponse<AssetDtos.AssetDetailResponse> update(@PathVariable Long id,
                                                             @Valid @RequestBody AssetDtos.AssetUpsertRequest request) {
        return ApiResponse.ok("更新成功，已重新进入审核", assetService.createOrUpdate(id, request));
    }

    @GetMapping("/assets/{id}")
    public ApiResponse<AssetDtos.AssetDetailResponse> detail(@PathVariable Long id) {
        return ApiResponse.ok(assetService.detail(id, true));
    }
}

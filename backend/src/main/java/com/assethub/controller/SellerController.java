package com.assethub.controller;

import com.assethub.common.ApiResponse;
import com.assethub.dto.AssetDtos;
import com.assethub.service.AssetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/seller/assets")
public class SellerController {

    private final AssetService assetService;

    @GetMapping
    public ApiResponse<List<AssetDtos.AssetSummaryResponse>> myAssets() {
        return ApiResponse.ok(assetService.myAssets());
    }

    @PostMapping
    public ApiResponse<AssetDtos.AssetDetailResponse> create(@Valid @RequestBody AssetDtos.AssetUpsertRequest request) {
        return ApiResponse.ok("提交审核成功", assetService.createOrUpdate(null, request));
    }

    @PutMapping("/{id}")
    public ApiResponse<AssetDtos.AssetDetailResponse> update(@PathVariable Long id,
                                                             @Valid @RequestBody AssetDtos.AssetUpsertRequest request) {
        return ApiResponse.ok("更新成功，已重新进入审核", assetService.createOrUpdate(id, request));
    }

    @GetMapping("/{id}")
    public ApiResponse<AssetDtos.AssetDetailResponse> detail(@PathVariable Long id) {
        return ApiResponse.ok(assetService.detail(id, true));
    }
}


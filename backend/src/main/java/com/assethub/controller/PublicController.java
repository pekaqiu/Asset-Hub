package com.assethub.controller;

import com.assethub.common.ApiResponse;
import com.assethub.dto.AssetDtos;
import com.assethub.service.AssetService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class PublicController {

    private final AssetService assetService;

    @GetMapping("/public/home")
    public ApiResponse<AssetDtos.HomeResponse> home() {
        return ApiResponse.ok(assetService.home());
    }

    @GetMapping("/assets")
    public ApiResponse<List<AssetDtos.AssetSummaryResponse>> assets(@RequestParam(required = false) String keyword,
                                                                    @RequestParam(required = false) Long categoryId,
                                                                    @RequestParam(required = false) Long licenseTypeId,
                                                                    @RequestParam(required = false) String assetType) {
        return ApiResponse.ok(assetService.publicList(keyword, categoryId, licenseTypeId, assetType));
    }

    @GetMapping("/assets/{id}")
    public ApiResponse<AssetDtos.AssetDetailResponse> detail(@PathVariable Long id) {
        return ApiResponse.ok(assetService.detail(id, false));
    }

    @GetMapping("/categories")
    public ApiResponse<List<AssetDtos.SimpleOption>> categories() {
        return ApiResponse.ok(assetService.categories());
    }

    @GetMapping("/licenses")
    public ApiResponse<List<AssetDtos.SimpleOption>> licenses() {
        return ApiResponse.ok(assetService.licenses());
    }
}


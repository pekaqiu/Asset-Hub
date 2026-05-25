package com.assethub.dto;

import com.assethub.domain.enums.AssetStatus;
import com.assethub.domain.enums.AssetType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class AssetDtos {

    public record AssetSpecRequest(
            String format,
            String textureSize,
            String polygonCount,
            String rigSupport,
            String animationSupport
    ) {}

    public record AssetUpsertRequest(
            @NotBlank(message = "素材标题不能为空")
            String title,
            @NotBlank(message = "素材简介不能为空")
            String description,
            @NotNull(message = "素材类型不能为空")
            AssetType assetType,
            @NotNull(message = "分类不能为空")
            Long categoryId,
            @NotNull(message = "授权类型不能为空")
            Long licenseTypeId,
            @NotNull(message = "价格不能为空")
            @DecimalMin(value = "0.01", message = "价格必须大于0")
            BigDecimal price,
            String engineTags,
            String coverImage,
            String filePath,
            List<String> previewImages,
            AssetSpecRequest spec
    ) {}

    public record AssetReviewRequest(
            @NotNull(message = "审核结果不能为空")
            Boolean approved,
            @NotBlank(message = "审核意见不能为空")
            String comment
    ) {}

    public record AssetSummaryResponse(
            Long id,
            String title,
            String description,
            AssetType assetType,
            AssetStatus status,
            BigDecimal price,
            Long soldCount,
            String engineTags,
            String coverImage,
            String categoryName,
            String licenseName,
            String sellerName,
            LocalDateTime createdAt
    ) {}

    public record AssetSpecResponse(
            String format,
            String textureSize,
            String polygonCount,
            String rigSupport,
            String animationSupport
    ) {}

    public record AssetDetailResponse(
            Long id,
            String title,
            String description,
            AssetType assetType,
            AssetStatus status,
            BigDecimal price,
            String engineTags,
            String coverImage,
            String filePath,
            String categoryName,
            String licenseName,
            String licenseDescription,
            String sellerName,
            String sellerBio,
            List<String> previewImages,
            AssetSpecResponse spec,
            LocalDateTime createdAt
    ) {}

    public record HomeResponse(
            List<String> banners,
            List<AssetSummaryResponse> featuredAssets,
            List<AssetSummaryResponse> popularAssets,
            List<SimpleOption> categories,
            List<NoticeDtos.NoticeResponse> notices
    ) {}

    public record SimpleOption(Long id, String name) {}
}

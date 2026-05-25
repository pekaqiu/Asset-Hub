package com.assethub.service;

import com.assethub.common.BusinessException;
import com.assethub.domain.enums.AssetStatus;
import com.assethub.domain.enums.UserRole;
import com.assethub.domain.model.Asset;
import com.assethub.domain.model.AssetMedia;
import com.assethub.domain.model.AssetSpec;
import com.assethub.domain.model.Category;
import com.assethub.domain.model.LicenseType;
import com.assethub.domain.model.ReviewRecord;
import com.assethub.domain.model.User;
import com.assethub.dto.AssetDtos;
import com.assethub.dto.NoticeDtos;
import com.assethub.repository.AssetMediaRepository;
import com.assethub.repository.AssetRepository;
import com.assethub.repository.AssetSpecRepository;
import com.assethub.repository.CategoryRepository;
import com.assethub.repository.LicenseTypeRepository;
import com.assethub.repository.NoticeRepository;
import com.assethub.repository.OrderItemRepository;
import com.assethub.repository.ReviewRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.assethub.domain.enums.NoticeStatus.PUBLISHED;

@Service
@RequiredArgsConstructor
public class AssetService {

    private final AssetRepository assetRepository;
    private final AssetMediaRepository assetMediaRepository;
    private final AssetSpecRepository assetSpecRepository;
    private final CategoryRepository categoryRepository;
    private final LicenseTypeRepository licenseTypeRepository;
    private final ReviewRecordRepository reviewRecordRepository;
    private final NoticeRepository noticeRepository;
    private final OrderItemRepository orderItemRepository;
    private final CurrentUserService currentUserService;

    public AssetDtos.HomeResponse home() {
        List<String> banners = List.of(
                "/placeholder-2d.svg",
                "/placeholder-3d.svg",
                "/placeholder-ui.svg"
        );
        Map<Long, Long> soldCountMap = getSoldCountMap();
        List<Asset> listedAssets = assetRepository.findByStatusAndDeletedFalseOrderByCreatedAtDesc(AssetStatus.LISTED);
        List<AssetDtos.AssetSummaryResponse> featured = listedAssets.stream()
                .limit(6)
                .map(asset -> toSummary(asset, soldCountMap))
                .toList();
        List<AssetDtos.AssetSummaryResponse> popular = listedAssets.stream()
                .filter(asset -> soldCountMap.getOrDefault(asset.getId(), 0L) > 0)
                .sorted(Comparator
                        .comparingLong((Asset asset) -> soldCountMap.getOrDefault(asset.getId(), 0L))
                        .reversed()
                        .thenComparing(Asset::getCreatedAt, Comparator.reverseOrder()))
                .limit(6)
                .map(asset -> toSummary(asset, soldCountMap))
                .toList();
        List<AssetDtos.SimpleOption> categories = categoryRepository.findAll().stream()
                .map(c -> new AssetDtos.SimpleOption(c.getId(), c.getName()))
                .toList();
        List<NoticeDtos.NoticeResponse> notices = noticeRepository.findTop5ByStatusOrderByCreatedAtDesc(PUBLISHED).stream()
                .map(n -> new NoticeDtos.NoticeResponse(n.getId(), n.getTitle(), n.getContent(), n.getStatus(), n.getCreatedAt()))
                .toList();
        return new AssetDtos.HomeResponse(banners, featured, popular, categories, notices);
    }

    public List<AssetDtos.AssetSummaryResponse> publicList(String keyword, Long categoryId, Long licenseTypeId, String assetType) {
        Specification<Asset> specification = (root, query, cb) -> {
            List<jakarta.persistence.criteria.Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("status"), AssetStatus.LISTED));
            predicates.add(cb.isFalse(root.get("deleted")));
            if (StringUtils.hasText(keyword)) {
                predicates.add(cb.like(root.get("title"), "%" + keyword.trim() + "%"));
            }
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            if (licenseTypeId != null) {
                predicates.add(cb.equal(root.get("licenseType").get("id"), licenseTypeId));
            }
            if (StringUtils.hasText(assetType)) {
                predicates.add(cb.equal(root.get("assetType"), Enum.valueOf(com.assethub.domain.enums.AssetType.class, assetType)));
            }
            query.orderBy(cb.desc(root.get("createdAt")));
            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
        Map<Long, Long> soldCountMap = getSoldCountMap();
        return assetRepository.findAll(specification).stream()
                .map(asset -> toSummary(asset, soldCountMap))
                .toList();
    }

    public AssetDtos.AssetDetailResponse detail(Long id, boolean sellerPreview) {
        Asset asset = assetRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "素材不存在"));
        if (!sellerPreview && (Boolean.TRUE.equals(asset.getDeleted()) || asset.getStatus() != AssetStatus.LISTED)) {
            throw new BusinessException(404, "素材不存在或未上架");
        }
        return toDetail(asset);
    }

    public List<AssetDtos.AssetSummaryResponse> myAssets() {
        User user = currentUserService.requireCurrentUser();
        Map<Long, Long> soldCountMap = getSoldCountMap();
        return assetRepository.findBySellerAndDeletedFalseOrderByCreatedAtDesc(user).stream()
                .map(asset -> toSummary(asset, soldCountMap))
                .toList();
    }

    public List<AssetDtos.AssetSummaryResponse> allAssetsForAdmin() {
        User user = currentUserService.requireCurrentUser();
        if (user.getRole() != UserRole.ADMIN) {
            throw new BusinessException(403, "无权查看全部素材");
        }
        Map<Long, Long> soldCountMap = getSoldCountMap();
        return assetRepository.findAll().stream()
                .filter(asset -> !Boolean.TRUE.equals(asset.getDeleted()))
                .map(asset -> toSummary(asset, soldCountMap))
                .toList();
    }

    public AssetDtos.AssetDetailResponse adminDetail(Long id) {
        User user = currentUserService.requireCurrentUser();
        if (user.getRole() != UserRole.ADMIN) {
            throw new BusinessException(403, "无权查看素材详情");
        }
        Asset asset = assetRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "素材不存在"));
        if (Boolean.TRUE.equals(asset.getDeleted())) {
            throw new BusinessException(404, "素材不存在");
        }
        return toDetail(asset);
    }

    @Transactional
    public AssetDtos.AssetDetailResponse createOrUpdate(Long id, AssetDtos.AssetUpsertRequest request) {
        User user = currentUserService.requireCurrentUser();
        if (user.getRole() == UserRole.USER) {
            throw new BusinessException(403, "普通用户不能上传素材");
        }
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new BusinessException("分类不存在"));
        LicenseType licenseType = licenseTypeRepository.findById(request.licenseTypeId())
                .orElseThrow(() -> new BusinessException("授权类型不存在"));

        Asset asset = id == null ? new Asset() : assetRepository.findById(id)
                .orElseThrow(() -> new BusinessException("素材不存在"));
        if (id != null && !asset.getSeller().getId().equals(user.getId())) {
            throw new BusinessException(403, "不能编辑他人素材");
        }
        if (id != null && asset.getStatus() == AssetStatus.LISTED) {
            throw new BusinessException("已上架素材不能直接编辑，请先下架后修改");
        }

        asset.setTitle(request.title());
        asset.setDescription(request.description());
        asset.setAssetType(request.assetType());
        asset.setCategory(category);
        asset.setLicenseType(licenseType);
        asset.setPrice(request.price());
        asset.setEngineTags(request.engineTags());
        asset.setCoverImage(StringUtils.hasText(request.coverImage()) ? request.coverImage() : "/placeholder-2d.svg");
        asset.setFilePath(request.filePath());
        asset.setSeller(user);
        asset.setDeleted(false);
        asset.setStatus(AssetStatus.PENDING_REVIEW);
        Asset saved = assetRepository.save(asset);

        AssetSpec spec = assetSpecRepository.findByAsset(saved).orElseGet(AssetSpec::new);
        spec.setAsset(saved);
        if (request.spec() != null) {
            spec.setFormat(request.spec().format());
            spec.setTextureSize(request.spec().textureSize());
            spec.setPolygonCount(request.spec().polygonCount());
            spec.setRigSupport(request.spec().rigSupport());
            spec.setAnimationSupport(request.spec().animationSupport());
        }
        assetSpecRepository.save(spec);

        saved.getMediaList().clear();
        assetMediaRepository.deleteAll(assetMediaRepository.findByAssetOrderBySortOrderAsc(saved));
        if (request.previewImages() != null) {
            int sort = 0;
            for (String image : request.previewImages()) {
                AssetMedia media = new AssetMedia();
                media.setAsset(saved);
                media.setMediaUrl(image);
                media.setSortOrder(sort++);
                assetMediaRepository.save(media);
            }
        }
        return toDetail(saved);
    }

    @Transactional
    public void review(Long assetId, AssetDtos.AssetReviewRequest request) {
        User admin = currentUserService.requireCurrentUser();
        if (admin.getRole() != UserRole.ADMIN) {
            throw new BusinessException(403, "无权审核素材");
        }
        Asset asset = assetRepository.findById(assetId)
                .orElseThrow(() -> new BusinessException("素材不存在"));
        asset.setStatus(request.approved() ? AssetStatus.LISTED : AssetStatus.REJECTED);
        assetRepository.save(asset);

        ReviewRecord record = new ReviewRecord();
        record.setAsset(asset);
        record.setReviewer(admin);
        record.setDecision(Boolean.TRUE.equals(request.approved())
                ? com.assethub.domain.enums.ReviewDecision.APPROVED
                : com.assethub.domain.enums.ReviewDecision.REJECTED);
        record.setComment(request.comment());
        reviewRecordRepository.save(record);
    }

    @Transactional
    public void toggleListStatus(Long assetId, boolean listed) {
        User admin = currentUserService.requireCurrentUser();
        if (admin.getRole() != UserRole.ADMIN) {
            throw new BusinessException(403, "无权操作素材");
        }
        Asset asset = assetRepository.findById(assetId)
                .orElseThrow(() -> new BusinessException("素材不存在"));
        asset.setStatus(listed ? AssetStatus.LISTED : AssetStatus.UNLISTED);
        assetRepository.save(asset);
    }

    @Transactional
    public void logicalDelete(Long assetId) {
        User admin = currentUserService.requireCurrentUser();
        if (admin.getRole() != UserRole.ADMIN) {
            throw new BusinessException(403, "无权删除素材");
        }
        Asset asset = assetRepository.findById(assetId)
                .orElseThrow(() -> new BusinessException("素材不存在"));
        asset.setDeleted(true);
        assetRepository.save(asset);
    }

    public List<AssetDtos.SimpleOption> categories() {
        return categoryRepository.findAll().stream()
                .map(c -> new AssetDtos.SimpleOption(c.getId(), c.getName()))
                .toList();
    }

    public List<AssetDtos.SimpleOption> licenses() {
        return licenseTypeRepository.findAll().stream()
                .map(l -> new AssetDtos.SimpleOption(l.getId(), l.getName()))
                .toList();
    }

    public AssetDtos.AssetSummaryResponse toSummary(Asset asset) {
        return toSummary(asset, getSoldCountMap());
    }

    public AssetDtos.AssetSummaryResponse toSummary(Asset asset, Map<Long, Long> soldCountMap) {
        return new AssetDtos.AssetSummaryResponse(
                asset.getId(),
                asset.getTitle(),
                asset.getDescription(),
                asset.getAssetType(),
                asset.getStatus(),
                asset.getPrice(),
                soldCountMap.getOrDefault(asset.getId(), 0L),
                asset.getEngineTags(),
                asset.getCoverImage(),
                asset.getCategory().getName(),
                asset.getLicenseType().getName(),
                asset.getSeller().getDisplayName(),
                asset.getCreatedAt()
        );
    }

    private Map<Long, Long> getSoldCountMap() {
        return orderItemRepository.summarizePaidSales().stream()
                .collect(Collectors.toMap(
                        OrderItemRepository.AssetSalesView::getAssetId,
                        OrderItemRepository.AssetSalesView::getSoldCount,
                        Long::max
                ));
    }

    public AssetDtos.AssetDetailResponse toDetail(Asset asset) {
        AssetSpec spec = assetSpecRepository.findByAsset(asset).orElse(null);
        List<String> previewImages = assetMediaRepository.findByAssetOrderBySortOrderAsc(asset).stream()
                .map(AssetMedia::getMediaUrl)
                .toList();
        AssetDtos.AssetSpecResponse specResponse = spec == null ? null
                : new AssetDtos.AssetSpecResponse(
                spec.getFormat(),
                spec.getTextureSize(),
                spec.getPolygonCount(),
                spec.getRigSupport(),
                spec.getAnimationSupport());
        return new AssetDtos.AssetDetailResponse(
                asset.getId(),
                asset.getTitle(),
                asset.getDescription(),
                asset.getAssetType(),
                asset.getStatus(),
                asset.getPrice(),
                asset.getEngineTags(),
                asset.getCoverImage(),
                asset.getFilePath(),
                asset.getCategory().getName(),
                asset.getLicenseType().getName(),
                asset.getLicenseType().getDescription(),
                asset.getSeller().getDisplayName(),
                asset.getSeller().getBio(),
                previewImages,
                specResponse,
                asset.getCreatedAt()
        );
    }
}

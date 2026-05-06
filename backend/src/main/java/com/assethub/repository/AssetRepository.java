package com.assethub.repository;

import com.assethub.domain.enums.AssetStatus;
import com.assethub.domain.enums.AssetType;
import com.assethub.domain.model.Asset;
import com.assethub.domain.model.Category;
import com.assethub.domain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface AssetRepository extends JpaRepository<Asset, Long>, JpaSpecificationExecutor<Asset> {

    List<Asset> findTop6ByStatusAndDeletedFalseOrderByCreatedAtDesc(AssetStatus status);

    long countByStatusAndDeletedFalse(AssetStatus status);

    List<Asset> findBySellerAndDeletedFalseOrderByCreatedAtDesc(User seller);

    boolean existsBySeller(User seller);

    List<Asset> findByAssetTypeAndStatusAndDeletedFalse(AssetType assetType, AssetStatus status);

    List<Asset> findByCategoryAndStatusAndDeletedFalse(Category category, AssetStatus status);
}

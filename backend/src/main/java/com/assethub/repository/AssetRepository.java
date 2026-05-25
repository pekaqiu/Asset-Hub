package com.assethub.repository;

import com.assethub.domain.enums.AssetStatus;
import com.assethub.domain.enums.AssetType;
import com.assethub.domain.model.Asset;
import com.assethub.domain.model.Category;
import com.assethub.domain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public interface AssetRepository extends JpaRepository<Asset, Long>, JpaSpecificationExecutor<Asset> {

    List<Asset> findTop6ByStatusAndDeletedFalseOrderByCreatedAtDesc(AssetStatus status);

    List<Asset> findByStatusAndDeletedFalseOrderByCreatedAtDesc(AssetStatus status);

    long countByStatusAndDeletedFalse(AssetStatus status);

    List<Asset> findBySellerAndDeletedFalseOrderByCreatedAtDesc(User seller);

    boolean existsBySeller(User seller);

    List<Asset> findByAssetTypeAndStatusAndDeletedFalse(AssetType assetType, AssetStatus status);

    List<Asset> findByCategoryAndStatusAndDeletedFalse(Category category, AssetStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select asset from Asset asset where asset.id = :id")
    Optional<Asset> findLockedById(@Param("id") Long id);
}

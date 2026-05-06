package com.assethub.repository;

import com.assethub.domain.model.Asset;
import com.assethub.domain.model.AssetMedia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssetMediaRepository extends JpaRepository<AssetMedia, Long> {
    List<AssetMedia> findByAssetOrderBySortOrderAsc(Asset asset);
}


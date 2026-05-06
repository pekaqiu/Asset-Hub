package com.assethub.repository;

import com.assethub.domain.model.Asset;
import com.assethub.domain.model.AssetSpec;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AssetSpecRepository extends JpaRepository<AssetSpec, Long> {
    Optional<AssetSpec> findByAsset(Asset asset);
}


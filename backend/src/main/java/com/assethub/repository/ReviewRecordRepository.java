package com.assethub.repository;

import com.assethub.domain.model.Asset;
import com.assethub.domain.model.ReviewRecord;
import com.assethub.domain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRecordRepository extends JpaRepository<ReviewRecord, Long> {
    List<ReviewRecord> findByAssetOrderByCreatedAtDesc(Asset asset);
    boolean existsByReviewer(User reviewer);
}

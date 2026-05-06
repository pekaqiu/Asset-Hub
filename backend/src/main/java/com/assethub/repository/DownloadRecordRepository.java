package com.assethub.repository;

import com.assethub.domain.model.DownloadRecord;
import com.assethub.domain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DownloadRecordRepository extends JpaRepository<DownloadRecord, Long> {
    List<DownloadRecord> findByUserOrderByCreatedAtDesc(User user);
    boolean existsByUser(User user);
}

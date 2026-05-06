package com.assethub.repository;

import com.assethub.domain.enums.NoticeStatus;
import com.assethub.domain.model.Notice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoticeRepository extends JpaRepository<Notice, Long> {
    List<Notice> findTop5ByStatusOrderByCreatedAtDesc(NoticeStatus status);
}


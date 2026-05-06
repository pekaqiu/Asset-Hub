package com.assethub.repository;

import com.assethub.domain.model.Order;
import com.assethub.domain.model.RefundRecord;
import com.assethub.domain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefundRecordRepository extends JpaRepository<RefundRecord, Long> {
    Optional<RefundRecord> findByOrder(Order order);
    boolean existsByApplicant(User applicant);
}

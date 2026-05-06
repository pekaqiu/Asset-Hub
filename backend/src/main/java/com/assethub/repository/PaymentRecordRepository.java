package com.assethub.repository;

import com.assethub.domain.model.Order;
import com.assethub.domain.model.PaymentRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRecordRepository extends JpaRepository<PaymentRecord, Long> {
    List<PaymentRecord> findByOrderOrderByCreatedAtDesc(Order order);
}


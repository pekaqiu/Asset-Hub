package com.assethub.repository;

import com.assethub.domain.enums.BalanceChangeType;
import com.assethub.domain.model.BalanceLedger;
import com.assethub.domain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BalanceLedgerRepository extends JpaRepository<BalanceLedger, Long> {
    List<BalanceLedger> findByUserOrderByCreatedAtDesc(User user);

    boolean existsByUserAndChangeType(User user, BalanceChangeType changeType);
}

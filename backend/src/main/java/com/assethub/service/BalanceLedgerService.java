package com.assethub.service;

import com.assethub.common.BusinessException;
import com.assethub.domain.enums.BalanceChangeType;
import com.assethub.domain.enums.UserRole;
import com.assethub.domain.model.BalanceLedger;
import com.assethub.domain.model.Order;
import com.assethub.domain.model.User;
import com.assethub.dto.BalanceDtos;
import com.assethub.repository.BalanceLedgerRepository;
import com.assethub.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BalanceLedgerService {

    private final BalanceLedgerRepository balanceLedgerRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;

    @Transactional
    public void record(User user,
                       BalanceChangeType changeType,
                       BigDecimal amount,
                       BigDecimal balanceAfter,
                       Order order,
                       String remark) {
        BalanceLedger ledger = new BalanceLedger();
        ledger.setUser(user);
        ledger.setChangeType(changeType);
        ledger.setAmount(amount);
        ledger.setBalanceAfter(balanceAfter);
        ledger.setOrder(order);
        ledger.setRemark(remark);
        balanceLedgerRepository.save(ledger);
    }

    @Transactional
    public void ensureInitialBalance(User user, BigDecimal initialBalance, String remark) {
        if (balanceLedgerRepository.existsByUserAndChangeType(user, BalanceChangeType.INITIAL_CREDIT)) {
            return;
        }
        record(user, BalanceChangeType.INITIAL_CREDIT, initialBalance, initialBalance, null, remark);
    }

    @Transactional(readOnly = true)
    public List<BalanceDtos.BalanceLedgerResponse> myLedger() {
        User user = currentUserService.requireCurrentUser();
        return balanceLedgerRepository.findByUserOrderByCreatedAtDesc(user).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BalanceDtos.BalanceLedgerResponse> ledgerByUserId(Long userId) {
        User admin = currentUserService.requireCurrentUser();
        if (admin.getRole() != UserRole.ADMIN) {
            throw new BusinessException(403, "无权查看余额明细");
        }
        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        return balanceLedgerRepository.findByUserOrderByCreatedAtDesc(targetUser).stream()
                .map(this::toResponse)
                .toList();
    }

    private BalanceDtos.BalanceLedgerResponse toResponse(BalanceLedger ledger) {
        return new BalanceDtos.BalanceLedgerResponse(
                ledger.getId(),
                ledger.getChangeType(),
                ledger.getAmount(),
                ledger.getBalanceAfter(),
                ledger.getOrder() == null ? null : ledger.getOrder().getId(),
                ledger.getOrder() == null ? null : ledger.getOrder().getOrderNo(),
                ledger.getRemark(),
                ledger.getCreatedAt()
        );
    }
}

package com.assethub.dto;

import com.assethub.domain.enums.BalanceChangeType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class BalanceDtos {

    public record BalanceLedgerResponse(
            Long id,
            BalanceChangeType changeType,
            BigDecimal amount,
            BigDecimal balanceAfter,
            Long orderId,
            String orderNo,
            String remark,
            LocalDateTime createdAt
    ) {}
}

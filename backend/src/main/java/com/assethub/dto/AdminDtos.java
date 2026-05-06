package com.assethub.dto;

import com.assethub.domain.enums.UserRole;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class AdminDtos {

    public record UserAdminResponse(
            Long id,
            String username,
            String email,
            String displayName,
            UserRole role,
            Boolean enabled,
            Boolean deleted,
            Boolean verified,
            BigDecimal balance,
            LocalDateTime createdAt,
            LocalDateTime deletedAt
    ) {}

    public record StatsResponse(
            long userCount,
            long assetCount,
            long pendingReviewCount,
            long orderCount,
            BigDecimal salesAmount,
            List<NoticeDtos.NoticeResponse> latestNotices
    ) {}
}

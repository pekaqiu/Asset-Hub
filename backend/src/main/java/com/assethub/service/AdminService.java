package com.assethub.service;

import com.assethub.common.BusinessException;
import com.assethub.domain.enums.AssetStatus;
import com.assethub.domain.enums.NoticeStatus;
import com.assethub.domain.enums.UserRole;
import com.assethub.domain.model.Notice;
import com.assethub.domain.model.User;
import com.assethub.dto.AdminDtos;
import com.assethub.dto.NoticeDtos;
import com.assethub.repository.AssetRepository;
import com.assethub.repository.CartItemRepository;
import com.assethub.repository.DownloadRecordRepository;
import com.assethub.repository.NoticeRepository;
import com.assethub.repository.NotificationRepository;
import com.assethub.repository.OrderRepository;
import com.assethub.repository.RefundRecordRepository;
import com.assethub.repository.ReviewRecordRepository;
import com.assethub.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final AssetRepository assetRepository;
    private final CartItemRepository cartItemRepository;
    private final DownloadRecordRepository downloadRecordRepository;
    private final NotificationRepository notificationRepository;
    private final OrderRepository orderRepository;
    private final RefundRecordRepository refundRecordRepository;
    private final ReviewRecordRepository reviewRecordRepository;
    private final NoticeRepository noticeRepository;
    private final CurrentUserService currentUserService;

    private static final int USERNAME_MAX_LENGTH = 50;
    private static final int EMAIL_MAX_LENGTH = 100;

    private void ensureAdmin() {
        User user = currentUserService.requireCurrentUser();
        if (user.getRole() != UserRole.ADMIN) {
            throw new BusinessException(403, "无管理员权限");
        }
    }

    public List<AdminDtos.UserAdminResponse> users() {
        ensureAdmin();
        return userRepository.findActiveUsers().stream()
                .map(user -> new AdminDtos.UserAdminResponse(
                        user.getId(), user.getUsername(), user.getEmail(), user.getDisplayName(),
                        user.getRole(), user.getEnabled(), user.getDeleted(), user.getVerified(), user.getBalance(),
                        user.getCreatedAt(), user.getDeletedAt()))
                .toList();
    }

    @Transactional
    public void toggleUser(Long userId, boolean enabled) {
        ensureAdmin();
        User user = userRepository.findById(userId).orElseThrow(() -> new BusinessException("用户不存在"));
        if (Boolean.TRUE.equals(user.getDeleted())) {
            throw new BusinessException("已注销用户不能修改启用状态");
        }
        user.setEnabled(enabled);
        userRepository.save(user);
    }

    @Transactional
    public void deleteUser(Long userId) {
        User admin = currentUserService.requireCurrentUser();
        ensureAdmin();
        if (admin.getId().equals(userId)) {
            throw new BusinessException("不能注销当前登录账号");
        }
        User user = userRepository.findById(userId).orElseThrow(() -> new BusinessException("用户不存在"));
        if (Boolean.TRUE.equals(user.getDeleted())) {
            throw new BusinessException("该用户已注销");
        }
        user.setUsername(buildArchivedUsername(user));
        user.setEmail(buildArchivedEmail(user));
        user.setDeleted(true);
        user.setDeletedAt(LocalDateTime.now());
        user.setEnabled(false);
        userRepository.save(user);
    }

    private String buildArchivedUsername(User user) {
        String suffix = "__deleted__" + user.getId();
        int baseMaxLength = Math.max(1, USERNAME_MAX_LENGTH - suffix.length());
        String base = trimToLength(user.getUsername(), baseMaxLength);
        return base + suffix;
    }

    private String buildArchivedEmail(User user) {
        String suffix = "__deleted__" + user.getId();
        String domain = "@deleted.local";
        int atIndex = user.getEmail().indexOf('@');
        String localPart = atIndex > -1 ? user.getEmail().substring(0, atIndex) : user.getEmail();
        int localPartMaxLength = Math.max(1, EMAIL_MAX_LENGTH - suffix.length() - domain.length());
        String archivedLocalPart = trimToLength(localPart, localPartMaxLength);
        return archivedLocalPart + suffix + domain;
    }

    private String trimToLength(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }

    @Transactional
    public NoticeDtos.NoticeResponse saveNotice(Long id, NoticeDtos.NoticeRequest request) {
        ensureAdmin();
        Notice notice = id == null ? new Notice() : noticeRepository.findById(id)
                .orElseThrow(() -> new BusinessException("公告不存在"));
        notice.setTitle(request.title());
        notice.setContent(request.content());
        notice.setStatus(request.status() == null ? NoticeStatus.DRAFT : request.status());
        Notice saved = noticeRepository.save(notice);
        return new NoticeDtos.NoticeResponse(saved.getId(), saved.getTitle(), saved.getContent(), saved.getStatus(), saved.getCreatedAt());
    }

    public List<NoticeDtos.NoticeResponse> notices() {
        ensureAdmin();
        return noticeRepository.findAll().stream()
                .map(n -> new NoticeDtos.NoticeResponse(n.getId(), n.getTitle(), n.getContent(), n.getStatus(), n.getCreatedAt()))
                .toList();
    }

    public AdminDtos.StatsResponse stats() {
        ensureAdmin();
        BigDecimal sales = orderRepository.findAll().stream()
                .filter(order -> order.getPaymentStatus() == com.assethub.domain.enums.PaymentStatus.SUCCESS)
                .map(order -> order.getTotalAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new AdminDtos.StatsResponse(
                userRepository.count(),
                assetRepository.count(),
                assetRepository.countByStatusAndDeletedFalse(AssetStatus.PENDING_REVIEW),
                orderRepository.count(),
                sales,
                noticeRepository.findTop5ByStatusOrderByCreatedAtDesc(NoticeStatus.PUBLISHED).stream()
                        .map(n -> new NoticeDtos.NoticeResponse(n.getId(), n.getTitle(), n.getContent(), n.getStatus(), n.getCreatedAt()))
                        .toList()
        );
    }
}

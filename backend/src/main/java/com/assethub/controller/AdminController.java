package com.assethub.controller;

import com.assethub.common.ApiResponse;
import com.assethub.dto.AdminDtos;
import com.assethub.dto.AssetDtos;
import com.assethub.dto.BalanceDtos;
import com.assethub.dto.NoticeDtos;
import com.assethub.dto.OrderDtos;
import com.assethub.service.AdminService;
import com.assethub.service.AssetService;
import com.assethub.service.BalanceLedgerService;
import com.assethub.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final AssetService assetService;
    private final OrderService orderService;
    private final BalanceLedgerService balanceLedgerService;

    @GetMapping("/users")
    public ApiResponse<List<AdminDtos.UserAdminResponse>> users() {
        return ApiResponse.ok(adminService.users());
    }

    @GetMapping("/users/{userId}/balance-ledgers")
    public ApiResponse<List<BalanceDtos.BalanceLedgerResponse>> userBalanceLedgers(@PathVariable Long userId) {
        return ApiResponse.ok(balanceLedgerService.ledgerByUserId(userId));
    }

    @PutMapping("/users/{userId}/enabled")
    public ApiResponse<Void> toggleUser(@PathVariable Long userId, @RequestParam boolean enabled) {
        adminService.toggleUser(userId, enabled);
        return ApiResponse.okMessage("用户状态已更新");
    }

    @DeleteMapping("/users/{userId}")
    public ApiResponse<Void> deleteUser(@PathVariable Long userId) {
        adminService.deleteUser(userId);
        return ApiResponse.okMessage("用户已注销");
    }

    @PostMapping("/assets/{assetId}/review")
    public ApiResponse<Void> reviewAsset(@PathVariable Long assetId, @Valid @RequestBody AssetDtos.AssetReviewRequest request) {
        assetService.review(assetId, request);
        return ApiResponse.okMessage("审核完成");
    }

    @GetMapping("/assets")
    public ApiResponse<List<AssetDtos.AssetSummaryResponse>> assets() {
        return ApiResponse.ok(assetService.allAssetsForAdmin());
    }

    @GetMapping("/assets/{assetId}")
    public ApiResponse<AssetDtos.AssetDetailResponse> assetDetail(@PathVariable Long assetId) {
        return ApiResponse.ok(assetService.adminDetail(assetId));
    }

    @PutMapping("/assets/{assetId}/status")
    public ApiResponse<Void> toggleStatus(@PathVariable Long assetId, @RequestParam boolean listed) {
        assetService.toggleListStatus(assetId, listed);
        return ApiResponse.okMessage("素材状态已更新");
    }

    @DeleteMapping("/assets/{assetId}")
    public ApiResponse<Void> deleteAsset(@PathVariable Long assetId) {
        assetService.logicalDelete(assetId);
        return ApiResponse.okMessage("素材已逻辑删除");
    }

    @GetMapping("/orders")
    public ApiResponse<List<OrderDtos.OrderResponse>> orders() {
        return ApiResponse.ok(orderService.allOrders());
    }

    @PostMapping("/refunds/review")
    public ApiResponse<Void> reviewRefund(@Valid @RequestBody OrderDtos.RefundReviewRequest request) {
        orderService.reviewRefund(request);
        return ApiResponse.okMessage("退款处理完成");
    }

    @GetMapping("/notices")
    public ApiResponse<List<NoticeDtos.NoticeResponse>> notices() {
        return ApiResponse.ok(adminService.notices());
    }

    @PostMapping("/notices")
    public ApiResponse<NoticeDtos.NoticeResponse> createNotice(@Valid @RequestBody NoticeDtos.NoticeRequest request) {
        return ApiResponse.ok(adminService.saveNotice(null, request));
    }

    @PutMapping("/notices/{id}")
    public ApiResponse<NoticeDtos.NoticeResponse> updateNotice(@PathVariable Long id,
                                                               @Valid @RequestBody NoticeDtos.NoticeRequest request) {
        return ApiResponse.ok(adminService.saveNotice(id, request));
    }

    @GetMapping("/stats")
    public ApiResponse<AdminDtos.StatsResponse> stats() {
        return ApiResponse.ok(adminService.stats());
    }
}

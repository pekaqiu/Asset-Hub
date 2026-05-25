package com.assethub.controller;

import com.assethub.common.ApiResponse;
import com.assethub.domain.model.Asset;
import com.assethub.dto.OrderDtos;
import com.assethub.service.FileStorageService;
import com.assethub.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final FileStorageService fileStorageService;

    @PostMapping
    public ApiResponse<OrderDtos.OrderResponse> create(@RequestBody(required = false) OrderDtos.CreateOrderRequest request) {
        return ApiResponse.ok(orderService.create(
                request == null ? new OrderDtos.CreateOrderRequest(List.of(), null, null) : request
        ));
    }

    @GetMapping
    public ApiResponse<List<OrderDtos.OrderResponse>> myOrders() {
        return ApiResponse.ok(orderService.myOrders());
    }

    @GetMapping("/purchases")
    public ApiResponse<List<OrderDtos.PurchaseRecordResponse>> purchases() {
        return ApiResponse.ok(orderService.myPurchaseRecords());
    }

    @PostMapping("/{id}/pay")
    public ApiResponse<OrderDtos.OrderResponse> pay(@PathVariable Long id) {
        return ApiResponse.ok("支付成功", orderService.pay(id));
    }

    @PostMapping("/refund")
    public ApiResponse<Void> refund(@Valid @RequestBody OrderDtos.RefundRequest request) {
        orderService.requestRefund(request);
        return ApiResponse.okMessage("退款申请已提交");
    }

    @GetMapping("/downloads")
    public ApiResponse<List<OrderDtos.OrderItemResponse>> downloads() {
        return ApiResponse.ok(orderService.myDownloads());
    }

    @GetMapping("/download/{assetId}")
    public ResponseEntity<Resource> download(@PathVariable Long assetId) {
        Asset asset = orderService.download(assetId);
        String storedFileName = fileStorageService.extractStoredFileName(asset.getFilePath());
        Resource resource = fileStorageService.loadAsZipResource(storedFileName, storedFileName);
        String zipName = buildZipName(asset.getTitle());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + zipName + "\"")
                .contentType(MediaType.parseMediaType("application/zip"))
                .body(resource);
    }

    private String buildZipName(String title) {
        String safeTitle = title == null ? "asset" : title
                .replaceAll("[\\\\/:*?\"<>|\\s]+", "-")
                .replaceAll("-{2,}", "-")
                .replaceAll("(^-+|-+$)", "");
        return (safeTitle.isBlank() ? "asset" : safeTitle) + ".zip";
    }
}

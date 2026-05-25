package com.assethub.controller;

import com.assethub.common.ApiResponse;
import com.assethub.dto.AuthDtos;
import com.assethub.dto.BalanceDtos;
import com.assethub.service.AuthService;
import com.assethub.service.BalanceLedgerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final BalanceLedgerService balanceLedgerService;

    @PostMapping("/register")
    public ApiResponse<AuthDtos.AuthResponse> register(@Valid @RequestBody AuthDtos.RegisterRequest request) {
        return ApiResponse.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ApiResponse<AuthDtos.AuthResponse> login(@Valid @RequestBody AuthDtos.LoginRequest request) {
        return ApiResponse.ok(authService.login(request));
    }

    @GetMapping("/me")
    public ApiResponse<AuthDtos.UserProfileResponse> me() {
        return ApiResponse.ok(authService.me());
    }

    @GetMapping("/balance-ledgers")
    public ApiResponse<List<BalanceDtos.BalanceLedgerResponse>> balanceLedgers() {
        return ApiResponse.ok(balanceLedgerService.myLedger());
    }

    @PutMapping("/profile")
    public ApiResponse<AuthDtos.UserProfileResponse> updateProfile(@Valid @RequestBody AuthDtos.UpdateProfileRequest request) {
        return ApiResponse.ok(authService.updateProfile(request));
    }

    @PutMapping("/password")
    public ApiResponse<Void> changePassword(@Valid @RequestBody AuthDtos.ChangePasswordRequest request) {
        authService.changePassword(request);
        return ApiResponse.okMessage("密码修改成功");
    }
}

package com.assethub.dto;

import com.assethub.domain.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class AuthDtos {

    public record RegisterRequest(
            @NotBlank(message = "用户名不能为空")
            @Size(min = 4, max = 20, message = "用户名长度需为4-20位")
            String username,
            @NotBlank(message = "邮箱不能为空")
            @Email(message = "邮箱格式不正确")
            String email,
            @NotBlank(message = "密码不能为空")
            @Size(min = 8, max = 32, message = "密码长度需为8-32位")
            String password,
            @NotBlank(message = "昵称不能为空")
            String displayName,
            UserRole role
    ) {}

    public record LoginRequest(
            @NotBlank(message = "用户名不能为空")
            String username,
            @NotBlank(message = "密码不能为空")
            String password
    ) {}

    public record AuthResponse(
            String token,
            Long userId,
            String username,
            String displayName,
            UserRole role
    ) {}

    public record UserProfileResponse(
            Long id,
            String username,
            String email,
            String displayName,
            UserRole role,
            Boolean verified,
            Boolean enabled,
            BigDecimal balance,
            String realName,
            String phone,
            String bio
    ) {}

    public record UpdateProfileRequest(
            @NotBlank(message = "昵称不能为空")
            String displayName,
            String realName,
            String phone,
            String bio
    ) {}

    public record ChangePasswordRequest(
            @NotBlank(message = "旧密码不能为空")
            String oldPassword,
            @NotBlank(message = "新密码不能为空")
            @Size(min = 8, max = 32, message = "新密码长度需为8-32位")
            String newPassword
    ) {}
}


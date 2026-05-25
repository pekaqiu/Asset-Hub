package com.assethub.service;

import com.assethub.common.BusinessException;
import com.assethub.domain.enums.UserRole;
import com.assethub.domain.model.User;
import com.assethub.dto.AuthDtos;
import com.assethub.repository.UserRepository;
import com.assethub.security.JwtService;
import com.assethub.security.SecurityUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final CurrentUserService currentUserService;
    private final BalanceLedgerService balanceLedgerService;

    @Transactional
    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new BusinessException("用户名已存在");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessException("邮箱已存在");
        }
        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setDisplayName(request.displayName());
        user.setRole(request.role() == null ? UserRole.USER : request.role());
        user.setBalance(new BigDecimal("500.00"));
        User saved = userRepository.save(user);
        balanceLedgerService.record(saved,
                com.assethub.domain.enums.BalanceChangeType.INITIAL_CREDIT,
                saved.getBalance(),
                saved.getBalance(),
                null,
                "注册初始余额");
        return buildAuthResponse(saved);
    }

    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        User existingUser = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new BusinessException(401, "账号不存在"));
        if (Boolean.TRUE.equals(existingUser.getDeleted())) {
            throw new BusinessException(403, "账号已注销");
        }
        if (!existingUser.getEnabled()) {
            throw new BusinessException(403, "账号已停用");
        }
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );
        User user = userRepository.findActiveByUsername(request.username())
                .orElseThrow(() -> new BusinessException(401, "账号不存在"));
        return buildAuthResponse(user);
    }

    public AuthDtos.UserProfileResponse me() {
        return toProfile(currentUserService.requireCurrentUser());
    }

    @Transactional
    public AuthDtos.UserProfileResponse updateProfile(AuthDtos.UpdateProfileRequest request) {
        User user = currentUserService.requireCurrentUser();
        user.setDisplayName(request.displayName());
        user.setRealName(request.realName());
        user.setPhone(request.phone());
        user.setBio(request.bio());
        return toProfile(userRepository.save(user));
    }

    @Transactional
    public void changePassword(AuthDtos.ChangePasswordRequest request) {
        User user = currentUserService.requireCurrentUser();
        if (!passwordEncoder.matches(request.oldPassword(), user.getPassword())) {
            throw new BusinessException("旧密码不正确");
        }
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    private AuthDtos.AuthResponse buildAuthResponse(User user) {
        String token = jwtService.generateToken(SecurityUser.from(user));
        return new AuthDtos.AuthResponse(token, user.getId(), user.getUsername(), user.getDisplayName(), user.getRole());
    }

    public AuthDtos.UserProfileResponse toProfile(User user) {
        return new AuthDtos.UserProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getDisplayName(),
                user.getRole(),
                user.getVerified(),
                user.getEnabled(),
                user.getBalance(),
                user.getRealName(),
                user.getPhone(),
                user.getBio()
        );
    }
}

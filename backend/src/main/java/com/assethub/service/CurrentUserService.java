package com.assethub.service;

import com.assethub.common.BusinessException;
import com.assethub.domain.model.User;
import com.assethub.repository.UserRepository;
import com.assethub.security.SecurityUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserRepository userRepository;

    public User requireCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof SecurityUser securityUser)) {
            throw new BusinessException(401, "请先登录");
        }
        return userRepository.findById(securityUser.id())
                .filter(user -> !Boolean.TRUE.equals(user.getDeleted()))
                .orElseThrow(() -> new BusinessException(401, "当前用户不存在或已注销"));
    }
}

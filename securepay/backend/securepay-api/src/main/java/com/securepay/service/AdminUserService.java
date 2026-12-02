package com.securepay.service;

import com.securepay.dto.response.AdminUserResponse;
import com.securepay.dto.response.PageResponse;
import com.securepay.entity.AccountStatus;
import com.securepay.entity.User;
import com.securepay.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.securepay.exception.ResourceNotFoundException;

import java.util.Locale;
import java.util.UUID;

@Service
public class AdminUserService {

    private static final int MAX_PAGE_SIZE = 100;

    private final UserRepository userRepository;

    public AdminUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminUserResponse> listUsers(int page, int size) {
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        Page<User> result = userRepository.findAll(
                PageRequest.of(Math.max(page, 0), safeSize, Sort.by("email")));
        Page<AdminUserResponse> mapped = result.map(this::toResponse);
        return new PageResponse<>(mapped.getContent(), mapped.getNumber(), mapped.getSize(),
                mapped.getTotalElements(), mapped.getTotalPages());
    }

    @Transactional
    public AdminUserResponse updateStatus(String adminEmail, UUID userId, AccountStatus newStatus) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        if (user.getEmail().equalsIgnoreCase(adminEmail.trim().toLowerCase(Locale.ROOT))) {
            throw new AccessDeniedException("Admins cannot change their own account status.");
        }

        user.setAccountStatus(newStatus);
        return toResponse(userRepository.save(user));
    }

    private AdminUserResponse toResponse(User u) {
        return new AdminUserResponse(u.getId(), u.getEmail(), u.getRole().name(), u.getAccountStatus().name());
    }
}
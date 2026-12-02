package com.securepay.controller;

import com.securepay.dto.request.UpdateAccountStatusRequest;
import com.securepay.dto.response.AdminUserResponse;
import com.securepay.dto.response.PageResponse;
import com.securepay.service.AdminUserService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")   // second layer, in addition to SecurityConfig
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @GetMapping
    public PageResponse<AdminUserResponse> list(@RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "20") int size) {
        return adminUserService.listUsers(page, size);
    }

    @PatchMapping("/{userId}/status")
    public AdminUserResponse updateStatus(@PathVariable UUID userId,
                                          @Valid @RequestBody UpdateAccountStatusRequest request,
                                          Authentication authentication) {
        return adminUserService.updateStatus(authentication.getName(), userId, request.status());
    }
}
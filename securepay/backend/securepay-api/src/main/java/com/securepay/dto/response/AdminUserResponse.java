package com.securepay.dto.response;

import java.util.UUID;

public record AdminUserResponse(
        UUID id,
        String email,
        String role,
        String accountStatus) {
}
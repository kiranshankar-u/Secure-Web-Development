package com.securepay.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.securepay.entity.AccountStatus;

@SpringBootTest
@AutoConfigureMockMvc
class RoleAuthorizationIntegrationTest {

    private static final String PAYMENT_BODY =
            "{\"receiverWalletId\":\"10bb6148-a57c-4eb8-b53a-3c307f4f667b\",\"amount\":1.00}";

    @Autowired
    private MockMvc mvc;


    @Test
    void anonymousIsRejectedWith401() throws Exception {
        mvc.perform(get("/api/admin/users")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/wallets/me")).andExpect(status().isUnauthorized());
    }


    @Test
    @WithMockUser(roles = "CUSTOMER")
    void customerCannotListUsers() throws Exception {
        mvc.perform(get("/api/admin/users")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void customerCannotChangeAccountStatus() throws Exception {
        mvc.perform(patch("/api/admin/users/{id}/status", UUID.randomUUID())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"BLOCKED\"}"))
                .andExpect(status().isForbidden());
    }


    @Test
    @WithMockUser(roles = "CUSTOMER")
    void customerPassesTheRoleCheckOnWalletEndpoints() throws Exception {
        // The mock user has no wallet row, so 404 is fine. The point is: not 401 or 403.
        int s = mvc.perform(get("/api/wallets/me")).andReturn().getResponse().getStatus();
        assertNotEquals(401, s);
        assertNotEquals(403, s);
    }


    @Test
    @WithMockUser(username = "admin@securepay.test", roles = "ADMIN")
    void adminCanListUsers() throws Exception {
        mvc.perform(get("/api/admin/users")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "admin@securepay.test", roles = "ADMIN")
    void adminPassesRoleCheckOnStatusUpdate() throws Exception {
        // Unknown user id: reaching the service (404) proves the role check passed
        mvc.perform(patch("/api/admin/users/{id}/status", UUID.randomUUID())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"" + AccountStatus.ACTIVE.name() + "\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminStatusUpdateWithoutCsrfIsRejected() throws Exception {
        mvc.perform(patch("/api/admin/users/{id}/status", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"BLOCKED\"}"))
                .andExpect(status().isForbidden());
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCannotReadWalletData() throws Exception {
        mvc.perform(get("/api/wallets/me")).andExpect(status().isForbidden());
        mvc.perform(get("/api/wallets/me/balance")).andExpect(status().isForbidden());
        mvc.perform(get("/api/wallets/me/transactions")).andExpect(status().isForbidden());
        mvc.perform(get("/api/wallets/me/ledger")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCannotMakePayments() throws Exception {
        mvc.perform(post("/api/payments")
                        .with(csrf())
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PAYMENT_BODY))
                .andExpect(status().isForbidden());
    }
}
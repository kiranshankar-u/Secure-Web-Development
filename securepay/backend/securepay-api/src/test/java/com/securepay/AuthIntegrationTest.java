package com.securepay;

import com.securepay.entity.AccountStatus;
import com.securepay.entity.User;
import com.securepay.entity.UserRole;
import com.securepay.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private static final String TEST_EMAIL = "auth.integration@securepay.test";
    private static final String TEST_PASSWORD = "SecurePayTestPass123!";

    @BeforeEach
    void setUp() {
        userRepository.findByEmail(TEST_EMAIL)
                .ifPresent(user -> userRepository.delete(user));

        User user = new User();
        user.setEmail(TEST_EMAIL);
        user.setPasswordHash(passwordEncoder.encode(TEST_PASSWORD));
        user.setRole(UserRole.CUSTOMER);
        user.setAccountStatus(AccountStatus.ACTIVE);

        userRepository.save(user);
    }

    @Test
    void unauthenticatedUserCannotAccessMe() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void validCredentialsAllowLogin() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "email": "auth.integration@securepay.test",
                                "password": "SecurePayTestPass123!"
                            }
                            """))
                .andExpect(status().isOk());
    }

    @Test
    void authenticatedUserCanAccessMe() throws Exception {

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "email": "auth.integration@securepay.test",
                                "password": "SecurePayTestPass123!"
                            }
                            """))
                .andExpect(status().isOk())
                .andReturn();

        mockMvc.perform(get("/api/auth/me")
                        .session((org.springframework.mock.web.MockHttpSession)
                                loginResult.getRequest().getSession(false)))
                .andExpect(status().isOk());
    }

    @Test
    void invalidPasswordIsRejected() throws Exception {

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "email": "auth.integration@securepay.test",
                                "password": "WrongPassword123!"
                            }
                            """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginWithoutCsrfTokenIsRejected() throws Exception {

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "email": "auth.integration@securepay.test",
                                "password": "SecurePayTestPass123!"
                            }
                            """))
                .andExpect(status().isForbidden());
    }

    @Test
    void sessionIdChangesAfterSuccessfulLogin() throws Exception {

        org.springframework.mock.web.MockHttpSession initialSession =
                new org.springframework.mock.web.MockHttpSession();

        String originalSessionId = initialSession.getId();

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .session(initialSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "email": "auth.integration@securepay.test",
                                "password": "SecurePayTestPass123!"
                            }
                            """))
                .andExpect(status().isOk())
                .andReturn();

        String newSessionId = loginResult.getRequest().getSession(false).getId();

        org.junit.jupiter.api.Assertions.assertNotEquals(
                originalSessionId, newSessionId);
    }

    @Test
    void logoutInvalidatesSession() throws Exception {

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "email": "auth.integration@securepay.test",
                                "password": "SecurePayTestPass123!"
                            }
                            """))
                .andExpect(status().isOk())
                .andReturn();

        org.springframework.mock.web.MockHttpSession session =
                (org.springframework.mock.web.MockHttpSession)
                        loginResult.getRequest().getSession(false);

        mockMvc.perform(post("/api/auth/logout")
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/auth/me")
                        .session(session))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void logoutWithoutCsrfTokenIsRejected() throws Exception {

        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isForbidden());
    }

    @Test
    void lockedAccountCannotLogin() throws Exception {
        User user = userRepository.findByEmail(TEST_EMAIL).orElseThrow();
        user.setAccountStatus(AccountStatus.LOCKED);
        userRepository.save(user);

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "email": "auth.integration@securepay.test",
                            "password": "SecurePayTestPass123!"
                        }
                        """))
                .andExpect(status().isUnauthorized());
    }

}
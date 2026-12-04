package com.securepay;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.securepay.entity.LedgerEntry;
import com.securepay.entity.EntryType;

import com.securepay.entity.AccountStatus;
import com.securepay.entity.User;
import com.securepay.entity.UserRole;
import com.securepay.entity.Wallet;
import com.securepay.entity.WalletStatus;
import com.securepay.entity.Transaction;
import com.securepay.entity.TransactionStatus;

import com.securepay.repository.UserRepository;
import com.securepay.repository.WalletRepository;
import com.securepay.repository.TransactionRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MvcResult;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.ArrayList;
import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.securepay.repository.LedgerEntryRepository;

import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MvcResult;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.securepay.entity.TransactionType;

@SpringBootTest
@AutoConfigureMockMvc
class WalletHistoryIntegrationTest {
    private static final String CUSTOMER_A_EMAIL = "history.a@securepay.test";
    private static final String CUSTOMER_B_EMAIL = "history.b@securepay.test";
    private static final String CUSTOMER_C_EMAIL = "history.c@securepay.test";
    private static final String TEST_PASSWORD = "HistoryTestPass123!";

    private UUID customerAWalletId;
    private UUID customerBWalletId;
    private UUID customerCWalletId;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private LedgerEntryRepository ledgerEntryRepository;

    private void cleanUpTestData(String email) {
        walletRepository.findByUser_Email(email).ifPresent(wallet -> {
            UUID walletId = wallet.getId();

            List<Transaction> transactions = new ArrayList<>();
            transactions.addAll(
                    transactionRepository.findBySenderWallet_IdOrderByCreatedAtDesc(walletId)
            );
            transactions.addAll(
                    transactionRepository.findByReceiverWallet_IdOrderByCreatedAtDesc(walletId)
            );

            for (Transaction transaction : transactions) {
                ledgerEntryRepository.deleteAll(
                        ledgerEntryRepository.findByTransaction_Id(transaction.getId())
                );

                transactionRepository.delete(transaction);
            }

            walletRepository.delete(wallet);
        });

        userRepository.findByEmail(email).ifPresent(userRepository::delete);
    }


    @BeforeEach
    void setUp() {
        cleanUpTestData(CUSTOMER_A_EMAIL);
        cleanUpTestData(CUSTOMER_B_EMAIL);
        cleanUpTestData(CUSTOMER_C_EMAIL);

        User customerA = new User();
        customerA.setEmail(CUSTOMER_A_EMAIL);
        customerA.setPasswordHash(passwordEncoder.encode(TEST_PASSWORD));
        customerA.setRole(UserRole.CUSTOMER);
        customerA.setAccountStatus(AccountStatus.ACTIVE);
        userRepository.save(customerA);

        User customerB = new User();
        customerB.setEmail(CUSTOMER_B_EMAIL);
        customerB.setPasswordHash(passwordEncoder.encode(TEST_PASSWORD));
        customerB.setRole(UserRole.CUSTOMER);
        customerB.setAccountStatus(AccountStatus.ACTIVE);
        userRepository.save(customerB);

        User customerC = new User();
        customerC.setEmail(CUSTOMER_C_EMAIL);
        customerC.setPasswordHash(passwordEncoder.encode(TEST_PASSWORD));
        customerC.setRole(UserRole.CUSTOMER);
        customerC.setAccountStatus(AccountStatus.ACTIVE);
        userRepository.save(customerC);

        Wallet walletA = new Wallet();
        walletA.setUser(customerA);
        walletA.setBalance(new BigDecimal("100.00"));
        walletA.setCurrency("EUR");
        walletA.setWalletStatus(WalletStatus.ACTIVE);
        walletRepository.save(walletA);

        Wallet walletB = new Wallet();
        walletB.setUser(customerB);
        walletB.setBalance(new BigDecimal("100.00"));
        walletB.setCurrency("EUR");
        walletB.setWalletStatus(WalletStatus.ACTIVE);
        walletRepository.save(walletB);

        Wallet walletC = new Wallet();
        walletC.setUser(customerC);
        walletC.setBalance(new BigDecimal("100.00"));
        walletC.setCurrency("EUR");
        walletC.setWalletStatus(WalletStatus.ACTIVE);
        walletRepository.save(walletC);

        customerAWalletId = walletA.getId();
        customerBWalletId = walletB.getId();
        customerCWalletId = walletC.getId();

        Transaction transactionAC = createTransaction(
                walletA, walletC, "10.00", "A to C");

        Transaction transactionBC = createTransaction(
                walletB, walletC, "20.00", "B to C");

        createLedgerEntry(transactionAC, walletA, "10.00",
                EntryType.DEBIT, "90.00");

        createLedgerEntry(transactionAC, walletC, "10.00",
                EntryType.CREDIT, "110.00");

        createLedgerEntry(transactionBC, walletB, "20.00",
                EntryType.DEBIT, "80.00");

        createLedgerEntry(transactionBC, walletC, "20.00",
                EntryType.CREDIT, "120.00");
    }

    private Transaction createTransaction(
            Wallet sender,
            Wallet receiver,
            String amount,
            String description) {

        Transaction transaction = new Transaction();
        transaction.setSenderWallet(sender);
        transaction.setReceiverWallet(receiver);
        transaction.setAmount(new BigDecimal(amount));
        transaction.setCurrency("EUR");
        transaction.setTransactionStatus(TransactionStatus.COMPLETED);
        transaction.setDescription(description);
        transaction.setIdempotencyKey(UUID.randomUUID());
        transaction.setTransactionType(TransactionType.PAYMENT);

        return transactionRepository.save(transaction);
    }

    private void createLedgerEntry(
            Transaction transaction,
            Wallet wallet,
            String amount,
            EntryType entryType,
            String balanceAfter) {

        LedgerEntry entry = new LedgerEntry();
        entry.setTransaction(transaction);
        entry.setWallet(wallet);
        entry.setAmount(new BigDecimal(amount));
        entry.setCurrency("EUR");
        entry.setEntryType(entryType);
        entry.setBalanceAfter(new BigDecimal(balanceAfter));

        ledgerEntryRepository.save(entry);
    }

    @Test
    void customerACanOnlySeeOwnTransactionHistory() throws Exception {
        MockHttpSession session = login(CUSTOMER_A_EMAIL);

        MvcResult result = mockMvc.perform(get("/api/wallets/me/transactions")
                        .session(session))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());

        org.junit.jupiter.api.Assertions.assertEquals(
        1, json.get("totalItems").asInt());

        org.junit.jupiter.api.Assertions.assertEquals(
        "A to C",
        json.get("items").get(0).get("description").asText());
    }

    @Test
    void customerBCanOnlySeeOwnTransactionHistory() throws Exception {
        MockHttpSession session = login(CUSTOMER_B_EMAIL);

        MvcResult result = mockMvc.perform(get("/api/wallets/me/transactions")
                        .session(session))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode json = objectMapper.readTree(
                result.getResponse().getContentAsString()
        );

        org.junit.jupiter.api.Assertions.assertEquals(
                1, json.get("totalItems").asInt()
        );

        org.junit.jupiter.api.Assertions.assertEquals(
                "B to C",
                json.get("items").get(0).get("description").asText()
        );
    }

    @Test
    void customerACanOnlySeeOwnLedgerEntries() throws Exception {
        MockHttpSession session = login(CUSTOMER_A_EMAIL);

        MvcResult result = mockMvc.perform(get("/api/wallets/me/ledger")
                        .session(session))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode json = objectMapper.readTree(
                result.getResponse().getContentAsString()
        );

        org.junit.jupiter.api.Assertions.assertEquals(
                1, json.get("totalItems").asInt()
        );

        org.junit.jupiter.api.Assertions.assertEquals(
                "DEBIT",
                json.get("items").get(0).get("entryType").asText()
        );

        org.junit.jupiter.api.Assertions.assertEquals(
                10.00,
                json.get("items").get(0).get("amount").asDouble(),
                0.001
        );
    }

    @Test
    void customerBCanOnlySeeOwnLedgerEntries() throws Exception {
        MockHttpSession session = login(CUSTOMER_B_EMAIL);

        MvcResult result = mockMvc.perform(get("/api/wallets/me/ledger")
                        .session(session))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode json = objectMapper.readTree(
                result.getResponse().getContentAsString()
        );

        org.junit.jupiter.api.Assertions.assertEquals(
                1, json.get("totalItems").asInt()
        );

        org.junit.jupiter.api.Assertions.assertEquals(
                "DEBIT",
                json.get("items").get(0).get("entryType").asText()
        );

        org.junit.jupiter.api.Assertions.assertEquals(
                20.00,
                json.get("items").get(0).get("amount").asDouble(),
                0.001
        );
    }

    @Test
    void transactionHistoryUsesDefaultPagination() throws Exception {
        MockHttpSession session = login(CUSTOMER_A_EMAIL);

        MvcResult result = mockMvc.perform(
                        get("/api/wallets/me/transactions")
                                .session(session))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode json = objectMapper.readTree(
                result.getResponse().getContentAsString()
        );

        org.junit.jupiter.api.Assertions.assertEquals(
                0, json.get("page").asInt());

        org.junit.jupiter.api.Assertions.assertEquals(
                20, json.get("size").asInt());
    }

    @Test
    void transactionHistoryAcceptsCustomPageSize() throws Exception {
        MockHttpSession session = login(CUSTOMER_A_EMAIL);

        MvcResult result = mockMvc.perform(
                        get("/api/wallets/me/transactions")
                                .param("page", "0")
                                .param("size", "5")
                                .session(session))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode json = objectMapper.readTree(
                result.getResponse().getContentAsString()
        );

        org.junit.jupiter.api.Assertions.assertEquals(
                0, json.get("page").asInt());

        org.junit.jupiter.api.Assertions.assertEquals(
                5, json.get("size").asInt());
    }

    @Test
    void transactionHistoryNormalizesNegativePageAndSize() throws Exception {
        MockHttpSession session = login(CUSTOMER_A_EMAIL);

        MvcResult result = mockMvc.perform(
                        get("/api/wallets/me/transactions")
                                .param("page", "-1")
                                .param("size", "-5")
                                .session(session))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode json = objectMapper.readTree(
                result.getResponse().getContentAsString()
        );

        org.junit.jupiter.api.Assertions.assertEquals(
                0, json.get("page").asInt());

        org.junit.jupiter.api.Assertions.assertEquals(
                1, json.get("size").asInt());
    }

    @Test
    void transactionHistoryEnforcesMaximumPageSize() throws Exception {
        MockHttpSession session = login(CUSTOMER_A_EMAIL);

        MvcResult result = mockMvc.perform(
                        get("/api/wallets/me/transactions")
                                .param("page", "0")
                                .param("size", "150")
                                .session(session))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode json = objectMapper.readTree(
                result.getResponse().getContentAsString()
        );

        org.junit.jupiter.api.Assertions.assertEquals(
                100, json.get("size").asInt());
    }

    private MockHttpSession login(String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                {
                  "email": "%s",
                  "password": "%s"
                }
                """.formatted(email, TEST_PASSWORD)))
                .andExpect(status().isOk())
                .andReturn();

        return (MockHttpSession) result.getRequest().getSession(false);
    }

}
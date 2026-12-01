package com.securepay.service;

import com.securepay.dto.request.PaymentRequest;
import com.securepay.entity.LedgerEntry;
import com.securepay.entity.Wallet;
import com.securepay.repository.LedgerEntryRepository;
import com.securepay.repository.TransactionRepository;
import com.securepay.repository.WalletRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Import;
import org.springframework.beans.factory.annotation.Qualifier;

import org.mockito.AdditionalAnswers;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicInteger;

// Deliberately NOT @Transactional: a test-managed transaction would wrap pay()
// and hide the real commit/rollback behaviour being verified.
@SpringBootTest
@Import(PaymentRollbackIntegrationTest.RollbackTestConfig.class)
class PaymentRollbackIntegrationTest {

    private static final String SENDER_EMAIL = "rollback.sender@securepay.test";
    private static final UUID RECEIVER_WALLET_ID =
            UUID.fromString("10bb6148-a57c-4eb8-b53a-3c307f4f667b");

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private LedgerEntryRepository ledgerEntryRepository;

    @Test
    void paymentShouldRollbackWhenSecondLedgerEntryFails() {

        // 1. Record initial balances
        Wallet senderBefore = walletRepository.findByUser_Email(SENDER_EMAIL)
                .orElseThrow(() -> new AssertionError("Test sender wallet not found"));
        UUID senderWalletId = senderBefore.getId();
        BigDecimal senderBalanceBefore = senderBefore.getBalance();

        BigDecimal receiverBalanceBefore = walletRepository.findById(RECEIVER_WALLET_ID)
                .orElseThrow(() -> new AssertionError("Test receiver wallet not found"))
                .getBalance();

        assertTrue(senderBalanceBefore.compareTo(new BigDecimal("20.00")) >= 0,
                "Sender needs at least 20.00 so the failure comes from the ledger, not the balance check");

        // 2. Record initial counts
        long transactionsBefore = transactionRepository.count();
        long ledgerBefore = ledgerEntryRepository.count();

        // 3. First save() runs the real method, the second throws
//        doCallRealMethod()
//                .doThrow(new RuntimeException("Injected ledger failure"))
//                .when(ledgerEntryRepository).save(any(LedgerEntry.class));

        // 4. Pay with a fresh UUID idempotency key
        UUID idempotencyKey = UUID.randomUUID();
        PaymentRequest request = new PaymentRequest(
                RECEIVER_WALLET_ID,
                new BigDecimal("20.00"),
                "rollback integration test");

        // 5. The injected exception must escape pay()
        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> paymentService.pay(SENDER_EMAIL, idempotencyKey, request));
        assertEquals("Injected ledger failure", thrown.getMessage());

        // 6. Everything must be rolled back
        BigDecimal senderBalanceAfter = walletRepository.findById(senderWalletId).orElseThrow().getBalance();
        BigDecimal receiverBalanceAfter = walletRepository.findById(RECEIVER_WALLET_ID).orElseThrow().getBalance();

        assertEquals(0, senderBalanceBefore.compareTo(senderBalanceAfter), "Sender balance changed");
        assertEquals(0, receiverBalanceBefore.compareTo(receiverBalanceAfter), "Receiver balance changed");
        assertEquals(transactionsBefore, transactionRepository.count(), "Transaction row was not rolled back");
        assertEquals(ledgerBefore, ledgerEntryRepository.count(), "Ledger entry was not rolled back");
        assertTrue(transactionRepository
                        .findBySenderWallet_IdAndIdempotencyKey(senderWalletId, idempotencyKey).isEmpty(),
                "A transaction with this idempotency key still exists");
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class RollbackTestConfig {

        @Bean
        @Primary
        LedgerEntryRepository failingLedgerEntryRepository(
                @Qualifier("ledgerEntryRepository")
                LedgerEntryRepository actualRepository) {

            AtomicInteger saveCounter = new AtomicInteger();

            LedgerEntryRepository delegate = Mockito.mock(
                    LedgerEntryRepository.class,
                    AdditionalAnswers.delegatesTo(actualRepository)
            );

            Mockito.doAnswer(invocation -> {

                if (saveCounter.incrementAndGet() == 2) {
                    throw new RuntimeException("Injected ledger failure");
                }

                LedgerEntry entry = invocation.getArgument(0);
                return actualRepository.save(entry);

            }).when(delegate).save(Mockito.any(LedgerEntry.class));

            return delegate;
        }
    }
}
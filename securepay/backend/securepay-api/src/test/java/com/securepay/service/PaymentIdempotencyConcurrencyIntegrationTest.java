    package com.securepay.service;

    import com.securepay.dto.request.PaymentRequest;
    import com.securepay.dto.response.PaymentResponse;
    import com.securepay.entity.Wallet;
    import com.securepay.repository.LedgerEntryRepository;
    import com.securepay.repository.TransactionRepository;
    import com.securepay.repository.WalletRepository;

    import org.junit.jupiter.api.Test;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.boot.test.context.SpringBootTest;

    import java.math.BigDecimal;
    import java.util.UUID;
    import java.util.concurrent.Callable;
    import java.util.concurrent.CountDownLatch;
    import java.util.concurrent.ExecutorService;
    import java.util.concurrent.Executors;
    import java.util.concurrent.Future;
    import java.util.concurrent.TimeUnit;

    import static org.junit.jupiter.api.Assertions.assertEquals;
    import static org.junit.jupiter.api.Assertions.assertTrue;

    import com.securepay.entity.User;
    import com.securepay.entity.UserRole;
    import com.securepay.entity.AccountStatus;
    import com.securepay.entity.WalletStatus;
    import com.securepay.repository.UserRepository;
    import org.junit.jupiter.api.BeforeEach;

    // Deliberately NOT @Transactional: each thread needs its own real transaction.
    @SpringBootTest
    class PaymentIdempotencyConcurrencyIntegrationTest {

        private static final String SENDER_EMAIL = "rollback.sender@securepay.test";
        private static final String RECEIVER_EMAIL = "rollback.receiver@securepay.test";
        private UUID RECEIVER_WALLET_ID;
        private static final BigDecimal AMOUNT = new BigDecimal("1.00");

        @BeforeEach
        void setUpTestWallets() {

            User senderUser = createOrGetUser(SENDER_EMAIL);
            User receiverUser = createOrGetUser(RECEIVER_EMAIL);

            createOrResetWallet(senderUser, new BigDecimal("500.00"));

            Wallet receiver = createOrResetWallet(
                    receiverUser,
                    new BigDecimal("100.00")
            );

            RECEIVER_WALLET_ID = receiver.getId();
        }

        private User createOrGetUser(String email) {

            User user = userRepository.findByEmail(email)
                    .orElseGet(User::new);

            user.setEmail(email);
            user.setPasswordHash("integration-test-password-hash");
            user.setRole(UserRole.CUSTOMER);
            user.setAccountStatus(AccountStatus.ACTIVE);

            return userRepository.saveAndFlush(user);
        }

        private Wallet createOrResetWallet(User user, BigDecimal balance) {

            Wallet wallet = walletRepository.findByUser_Email(user.getEmail())
                    .orElseGet(Wallet::new);

            wallet.setUser(user);
            wallet.setBalance(balance);
            wallet.setCurrency("EUR");
            wallet.setWalletStatus(WalletStatus.ACTIVE);

            return walletRepository.saveAndFlush(wallet);
        }

        @Autowired
        private UserRepository userRepository;

        @Autowired
        private PaymentService paymentService;

        @Autowired
        private WalletRepository walletRepository;

        @Autowired
        private TransactionRepository transactionRepository;

        @Autowired
        private LedgerEntryRepository ledgerEntryRepository;

        @Test
        void concurrentRequestsWithSameIdempotencyKeyShouldCreateOnePayment()
                throws Exception {

            // 5. Load sender and receiver wallets
            Wallet sender = walletRepository.findByUser_Email(SENDER_EMAIL)
                    .orElseThrow(() -> new AssertionError("Test sender wallet not found"));
            UUID senderWalletId = sender.getId();
            Wallet receiver = walletRepository.findById(RECEIVER_WALLET_ID)
                    .orElseThrow(() -> new AssertionError("Test receiver wallet not found"));

            // 6. Record initial balances and counts
            BigDecimal senderBefore = sender.getBalance();
            BigDecimal receiverBefore = receiver.getBalance();
            assertTrue(senderBefore.compareTo(AMOUNT) >= 0,
                    "Sender needs enough funds, otherwise the test fails for the wrong reason");
            long transactionsBefore = transactionRepository.count();
            long ledgerBefore = ledgerEntryRepository.count();

            // 7. One idempotency key shared by both requests
            UUID idempotencyKey = UUID.randomUUID();

            // 8. One identical request
            PaymentRequest request = new PaymentRequest(
                    RECEIVER_WALLET_ID, AMOUNT, "idempotency concurrency test");

            // 9-11. Two worker threads released at the same moment
            ExecutorService executor = Executors.newFixedThreadPool(2);
            CountDownLatch ready = new CountDownLatch(2);
            CountDownLatch start = new CountDownLatch(1);

            Callable<PaymentResponse> task = () -> {
                ready.countDown();
                start.await();
                return paymentService.pay(SENDER_EMAIL, idempotencyKey, request);
            };

            try {
                Future<PaymentResponse> first = executor.submit(task);
                Future<PaymentResponse> second = executor.submit(task);

                assertTrue(ready.await(5, TimeUnit.SECONDS), "Workers did not start");
                start.countDown();

                // get() rethrows any exception from the worker, which fails the test with the cause
                PaymentResponse r1 = first.get(30, TimeUnit.SECONDS);
                PaymentResponse r2 = second.get(30, TimeUnit.SECONDS);

                // 12. Both calls must return the same transaction
                assertEquals(r1.transactionId(), r2.transactionId(),
                        "Both requests should return the same transaction");
            } finally {
                executor.shutdownNow();
            }

            // 13. Exactly one payment happened
            BigDecimal senderAfter = walletRepository.findById(senderWalletId).orElseThrow().getBalance();
            BigDecimal receiverAfter = walletRepository.findById(RECEIVER_WALLET_ID).orElseThrow().getBalance();

            assertEquals(0, senderBefore.subtract(AMOUNT).compareTo(senderAfter),
                    "Sender should be debited exactly once");
            assertEquals(0, receiverBefore.add(AMOUNT).compareTo(receiverAfter),
                    "Receiver should be credited exactly once");
            assertEquals(transactionsBefore + 1, transactionRepository.count(),
                    "Exactly one transaction row expected");
            assertEquals(ledgerBefore + 2, ledgerEntryRepository.count(),
                    "Exactly one DEBIT and one CREDIT expected");
            assertTrue(transactionRepository
                            .findBySenderWallet_IdAndIdempotencyKey(senderWalletId, idempotencyKey).isPresent(),
                    "Transaction for the key should exist");
        }
    }
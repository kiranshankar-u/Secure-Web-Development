package com.securepay.controller;

import com.securepay.dto.response.WalletResponse;
import com.securepay.dto.response.LedgerEntryResponse;
import com.securepay.dto.response.TransactionResponse;
import com.securepay.dto.response.WalletBalanceResponse;
import com.securepay.dto.response.PageResponse;
import com.securepay.service.WalletHistoryService;
import com.securepay.service.WalletService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;
import com.securepay.dto.request.DepositRequest;
import com.securepay.dto.response.DepositResponse;
import com.securepay.service.DepositService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import java.util.UUID;

@RestController
@RequestMapping("/api/wallets")
public class WalletController{
    private final WalletService walletService;
    private final WalletHistoryService walletHistoryService;
    private final DepositService depositService;

    public WalletController(WalletService walletService, WalletHistoryService walletHistoryService,
                            DepositService depositService){
        this.walletService = walletService;
        this.walletHistoryService = walletHistoryService;
        this.depositService = depositService;
    }

    @GetMapping("/me")
    public WalletResponse getMyWallet(Authentication authentication){
        return walletService.getMyWallet(authentication.getName());
    }

    @GetMapping("/me/balance")
    public WalletBalanceResponse getMyWalletBalance(Authentication authentication){
        return walletService.getMyWalletBalance(authentication.getName());
    }

    @GetMapping("/me/transactions")
    public PageResponse<TransactionResponse> getMyTransactions(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size){
        return walletHistoryService.getMyTransactions(authentication.getName(), page,size);
    }

    @GetMapping("/me/ledger")
    public PageResponse<LedgerEntryResponse> getMyLedger(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return walletHistoryService.getMyLedger(authentication.getName(),page, size);
    }

    @PostMapping("/me/deposit")
    public ResponseEntity<DepositResponse> deposit(
            Authentication authentication,
            @RequestHeader("Idempotency-Key") UUID idempotencyKey,
            @Valid @RequestBody DepositRequest request) {

        DepositResponse response = depositService.deposit(
                authentication.getName(),
                idempotencyKey,
                request
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
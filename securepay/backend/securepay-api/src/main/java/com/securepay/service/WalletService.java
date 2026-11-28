package com.securepay.service;

import com.securepay.dto.response.WalletResponse;
import com.securepay.dto.response.WalletBalanceResponse;
import com.securepay.entity.User;
import com.securepay.entity.Wallet;
import com.securepay.repository.UserRepository;
import com.securepay.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.securepay.exception.ResourceNotFoundException;

import java.util.Locale;
import java.util.UUID;

@Service
public class WalletService{
    private final WalletRepository walletRepository;
    private final UserRepository userRepository;

    public WalletService(WalletRepository walletRepository, UserRepository userRepository){
        this.walletRepository = walletRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly =true)
    public WalletResponse getMyWallet(String authenticatedEmail){
        User user = userRepository.findByEmail(authenticatedEmail.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        UUID userId = user.getId();

        Wallet wallet = walletRepository.findByUser_Id(userId).orElseThrow(() -> new ResourceNotFoundException("Wallet not found."));

        return new WalletResponse(
                wallet.getId(),
                wallet.getBalance(),
                wallet.getCurrency(),
                wallet.getWalletStatus().name(),
                wallet.getCreatedAt());
    }

    @Transactional(readOnly =true)
    public WalletBalanceResponse getMyWalletBalance(String authenticatedEmail){
        Wallet wallet = findWalletByEmail(authenticatedEmail);
        return new WalletBalanceResponse(wallet.getBalance(), wallet.getCurrency());

    }

    private Wallet findWalletByEmail(String authenticatedEmail) {
        return walletRepository
                .findByUser_Email(authenticatedEmail.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found."));
    }

}
package com.securepay.service;

import com.securepay.dto.request.RegisterRequest;
import com.securepay.dto.response.RegisterResponse;

import com.securepay.entity.User;
import com.securepay.entity.UserRole;
import com.securepay.entity.AccountStatus;
import com.securepay.entity.Wallet;
import com.securepay.entity.WalletStatus;
import com.securepay.repository.UserRepository;
import com.securepay.repository.WalletRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;
import java.math.BigDecimal;

@Service
public class RegistrationService{
    private static final String DEFAULT_CURRENCY = "EUR";

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(UserRepository userRepository, WalletRepository walletRepository, PasswordEncoder passwordEncoder){
        this.userRepository=userRepository;
        this.walletRepository=walletRepository;
        this.passwordEncoder=passwordEncoder;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request){

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new PasswordMismatchException();
        }

        if (request.getPassword().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new PasswordMismatchException("Password is too long.");
        }

        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        if(userRepository.findByEmail(email).isPresent()){
            throw new EmailAlreadyExistsException(email);
        }

        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(UserRole.CUSTOMER);
        user.setAccountStatus(AccountStatus.ACTIVE);

        User savedUser = userRepository.save(user);

        Wallet wallet = new Wallet();
        wallet.setUser(savedUser);
        wallet.setBalance(BigDecimal.ZERO);
        wallet.setCurrency(DEFAULT_CURRENCY);
        wallet.setWalletStatus(WalletStatus.ACTIVE);

        walletRepository.save(wallet);

        return new RegisterResponse(savedUser.getId(), savedUser.getEmail());
    }
}
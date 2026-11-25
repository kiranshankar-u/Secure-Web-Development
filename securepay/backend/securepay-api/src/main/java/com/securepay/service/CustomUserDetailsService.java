package com.securepay.service;

import com.securepay.entity.AccountStatus;
import com.securepay.entity.User;
import com.securepay.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class CustomUserDetailsService implements UserDetailsService{
    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException{
        if(email == null || email.isBlank()){
            throw new UsernameNotFoundException("Invalid credentials.");
        }
        User user = userRepository.findByEmail(email.trim().toLowerCase(Locale.ROOT)).orElseThrow(() -> new UsernameNotFoundException("Invalid credentials."));

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .roles(user.getRole().name())
                .disabled(user.getAccountStatus() != AccountStatus.ACTIVE)
                .build();
    }
}
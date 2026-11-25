package com.securepay.service;

import com.securepay.entity.User;
import com.securepay.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;


@Service
@Transactional(readOnly=true)
public class UserService{
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    public Optional<User> findByEmail(String email){
        return userRepository.findByEmail(normalizeEmail(email));
    }

    public Optional<User> findById(UUID id){
        return userRepository.findById(id);
    }

    public boolean emailExists(String email){
        return userRepository.findByEmail(normalizeEmail(email)).isPresent();
    }

    private String normalizeEmail(String email){
        if (email ==null){
            throw new IllegalArgumentException("Email must not be null.");
        }
        String trimmed = email.trim();

        if (trimmed.isEmpty()){
            throw new IllegalArgumentException("Email must not be empty.");
        }
        return trimmed.toLowerCase(Locale.ROOT);
    }
}
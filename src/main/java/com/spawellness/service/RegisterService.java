package com.spawellness.service;

import com.spawellness.dto.RegisterRequest;
import com.spawellness.exception.EmailAlreadyExistsException;
import com.spawellness.model.Customer;
import com.spawellness.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class RegisterService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegisterService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void register(RegisterRequest request) {
        userRepository.findByEmail(request.getEmail()).ifPresent(user -> {
            throw new EmailAlreadyExistsException("Вече има потребител, регистриран с този имейл!");
        });

        String encodedPassword = passwordEncoder.encode(request.getPassword());
        Customer customer = new Customer(request.getName(), request.getEmail(), encodedPassword, request.getPhone());
        userRepository.save(customer);
    }
}

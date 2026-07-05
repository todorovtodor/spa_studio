package com.spawellness.service;

import com.spawellness.dto.ForgotPasswordRequest;
import com.spawellness.dto.LoginRequest;
import com.spawellness.dto.LoginResponse;
import com.spawellness.dto.ResetPasswordRequest;
import com.spawellness.exception.BadCredentialsException;
import com.spawellness.model.User;
import com.spawellness.repository.UserRepository;
import io.jsonwebtoken.JwtException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class LoginService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final MailService mailService;

    public LoginService(AuthenticationManager authenticationManager, UserRepository userRepository,
                        JwtService jwtService, PasswordEncoder passwordEncoder, MailService mailService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.mailService = mailService;
    }

    public LoginResponse authenticateUser(LoginRequest loginRequest) {
        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(
                loginRequest.getEmail(),
                loginRequest.getPassword()
        );

        try {
            authenticationManager.authenticate(token);
            User user = userRepository.findByEmail(loginRequest.getEmail())
                    .orElseThrow(() -> new BadCredentialsException("Невалидни данни!"));

            String jwtToken = jwtService.generateToken(user);

            return new LoginResponse(jwtToken);
        } catch (AuthenticationException ex) {
            throw new BadCredentialsException("Невалидни данни!");
        }
    }

    public void generateResetToken(ForgotPasswordRequest resetPasswordRequest) {
        String email = resetPasswordRequest.getEmail();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Няма потребител с такъв имейл"));

        String resetToken = jwtService.generateResetPasswordToken(user);
        String resetLink = "http://localhost:3000/reset-password?token=" + resetToken;
        mailService.sendForgotPasswordEmail(email, resetLink);
    }

    public void resetPassword(ResetPasswordRequest resetPasswordRequest) {
        String newPassword = resetPasswordRequest.getNewPassword();
        String token = resetPasswordRequest.getToken();

        try {
            if (!jwtService.isResetPasswordToken(token)) {
                throw new RuntimeException("Невалиден токен за смяна на парола");
            }
        } catch (JwtException e) {
            throw new RuntimeException("Невалиден или изтекъл токен");
        }

        String email = jwtService.extractUsername(token);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Няма потребител с такъв имейл"));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

}


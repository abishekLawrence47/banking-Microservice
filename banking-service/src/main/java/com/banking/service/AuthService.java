package com.banking.service;

import com.banking.dto.ApiResponse;
import com.banking.dto.AuthResponse;
import com.banking.dto.LoginRequest;
import com.banking.dto.RegisterRequest;
import com.banking.entity.Account;
import com.banking.entity.User;
import com.banking.repository.AccountRepository;
import com.banking.repository.UserRepository;
import com.banking.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public ApiResponse<AuthResponse> register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            return ApiResponse.error(409, "Email already registered");
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setRole(User.Role.CUSTOMER);
        User savedUser = userRepository.save(user);

        Account account = new Account();
        account.setUser(savedUser);
        account.setAccountNumber("ACC" + String.format("%06d", savedUser.getId()));
        account.setBalance(BigDecimal.ZERO);
        account.setAccountType(
                "CURRENT".equalsIgnoreCase(request.getAccountType())
                        ? Account.AccountType.CURRENT
                        : Account.AccountType.SAVINGS
        );
        accountRepository.save(account);

        String token = jwtService.generateToken(savedUser.getEmail());

        AuthResponse authResponse = new AuthResponse(
                token, "Bearer",
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.getRole().name()
        );

        return ApiResponse.created("Registration successful", authResponse);
    }

    public ApiResponse<AuthResponse> login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail()).orElse(null);

        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ApiResponse.error(401, "Invalid email or password");
        }

        String token = jwtService.generateToken(user.getEmail());

        AuthResponse authResponse = new AuthResponse(
                token, "Bearer",
                user.getId(),
                user.getEmail(),
                user.getRole().name()
        );

        return ApiResponse.success("Login successful", authResponse);
    }
}
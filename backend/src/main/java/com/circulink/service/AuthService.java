package com.circulink.service;

import com.circulink.dto.AuthResponse;
import com.circulink.dto.LoginRequest;
import com.circulink.dto.RegisterRequest;
import com.circulink.exception.AuthenticationException;
import com.circulink.exception.DuplicateUserException;
import com.circulink.model.User;
import com.circulink.model.Wallet;
import com.circulink.repository.UserRepository;
import com.circulink.repository.WalletRepository;
import com.circulink.security.JwtService;
import com.circulink.util.UserFactory;
import com.circulink.util.ValidationUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuditService auditService;

    public AuthService(UserRepository userRepository,
                       WalletRepository walletRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuditService auditService) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.auditService = auditService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String username = request.getUsername().trim();
        String email = request.getEmail().trim().toLowerCase();

        ValidationUtil.validatePasswordStrength(request.getPassword());
        ValidationUtil.validatePhone(request.getPhone());

        if (userRepository.existsByUsername(username)) {
            throw new DuplicateUserException("Username '" + username + "' is already taken.");
        }
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateUserException("Email '" + email + "' is already registered.");
        }

        String encodedPassword = passwordEncoder.encode(request.getPassword());
        User user = UserFactory.createUser(request, encodedPassword);
        User saved = userRepository.save(user);

        walletRepository.save(new Wallet(saved));
        auditService.log(saved.getId(), "USER_REGISTERED", "User", saved.getId(),
                "Registered " + saved.getRole() + " account for " + saved.getUsername());

        String token = jwtService.generateToken(saved);
        return new AuthResponse(token, saved.getId(), saved.getUsername(), saved.getEmail(),
                saved.getRole(), saved.getZone(), saved.getCapabilities());
    }

    public AuthResponse login(LoginRequest request) {
        String identifier = request.getUsername().trim();
        User user = userRepository.findByUsernameOrEmail(identifier, identifier.toLowerCase())
                .orElseThrow(() -> new AuthenticationException("Invalid username or password."));

        if (!user.isActive()) {
            throw new AuthenticationException("Account is deactivated.");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new AuthenticationException("Invalid username or password.");
        }

        auditService.log(user.getId(), "USER_LOGIN", "User", user.getId(),
                "Successful login for " + user.getUsername());

        String token = jwtService.generateToken(user);
        return new AuthResponse(token, user.getId(), user.getUsername(), user.getEmail(),
                user.getRole(), user.getZone(), user.getCapabilities());
    }
}

package com.legaltech.auditapi.auth;

import com.legaltech.auditapi.dto.auth.AuthDtos;
import com.legaltech.auditapi.model.User;
import com.legaltech.auditapi.repository.UserRepository;
import com.legaltech.auditapi.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;
    private final AuthenticationManager authManager;
    public AuthService(UserRepository repo, PasswordEncoder encoder, JwtService jwtService, AuthenticationManager authManager) {
        this.repo = repo; this.encoder = encoder; this.jwtService = jwtService; this.authManager = authManager;
    }
    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest req) {
        if (repo.existsByEmail(req.email)) throw new IllegalArgumentException("Email already registered");
        User u = new User();
        u.setEmail(req.email); u.setPassword(encoder.encode(req.password)); u.setRole("USER");
        repo.save(u);
        return new AuthDtos.AuthResponse(jwtService.generateToken(u.getEmail()), u.getEmail());
    }
    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest req) {
        authManager.authenticate(new UsernamePasswordAuthenticationToken(req.email, req.password));
        return new AuthDtos.AuthResponse(jwtService.generateToken(req.email), req.email);
    }
}

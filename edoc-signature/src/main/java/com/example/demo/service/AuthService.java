package com.example.demo.service;

import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.LoginResponse;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.JwtTokenProvider;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class AuthService {

    private final AuthenticationManager authManager;
    private final UserRepository userRepo;
    private final PasswordEncoder encoder;
    private final JwtTokenProvider jwt;

    public AuthService(AuthenticationManager am, UserRepository ur, PasswordEncoder pe, JwtTokenProvider jwt) {
        this.authManager = am;
        this.userRepo = ur;
        this.encoder = pe;
        this.jwt = jwt;
    }

    public void register(RegisterRequest r) {
        if (userRepo.existsByUsername(r.getUsername())) throw new IllegalArgumentException("Username already exists");
        if (userRepo.existsByEmail(r.getEmail())) throw new IllegalArgumentException("Email already exists");

        User u = new User();
        u.setUsername(r.getUsername());
        u.setEmail(r.getEmail());
        u.setPassword(encoder.encode(r.getPassword()));
        u.setRoles((r.getRoles()==null || r.getRoles().isEmpty()) ? Set.of("ROLE_USER") : r.getRoles());
        userRepo.save(u);
    }

    public LoginResponse login(LoginRequest req) {
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword()));
        // if we reached here, credentials are valid
        String access = jwt.generateAccessToken(req.getUsername());
        String refresh = jwt.generateRefreshToken(req.getUsername());
        return new LoginResponse(access, req.getUsername(), refresh);
    }

    public String refreshAccess(String refreshToken) {
        if (!jwt.isValid(refreshToken)) throw new BadCredentialsException("Invalid refresh token");
        String username = jwt.getUsername(refreshToken);
        return jwt.generateAccessToken(username);
    }
}

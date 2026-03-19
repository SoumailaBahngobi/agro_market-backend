package com.bios.agroMarket.service;

import com.bios.agroMarket.dto.request.LoginRequest;
import com.bios.agroMarket.dto.request.RegisterRequest;
import com.bios.agroMarket.entity.User;
import com.bios.agroMarket.repository.UserRepository;
import com.bios.agroMarket.security.JwtUtil;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository        userRepository;
    private final PasswordEncoder       passwordEncoder;
    private final JwtUtil               jwtUtil;
    private final AuthenticationManager authenticationManager;

    // PasswordEncoder et AuthenticationManager injectés @Lazy
    // pour couper les deux branches du cycle
    public UserService(
            UserRepository userRepository,
            @Lazy PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil,
            @Lazy AuthenticationManager authenticationManager) {
        this.userRepository        = userRepository;
        this.passwordEncoder       = passwordEncoder;
        this.jwtUtil               = jwtUtil;
        this.authenticationManager = authenticationManager;
    }

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
            .orElseThrow(() ->
                new UsernameNotFoundException("Utilisateur introuvable : " + email));
    }

    public Map<String, Object> register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("Cet email est déjà utilisé");
        }
        User user = User.builder()
            .name(req.getName())
            .email(req.getEmail())
            .password(passwordEncoder.encode(req.getPassword()))
            .phone(req.getPhone())
            .address(req.getAddress())
            .role(User.Role.USER)
            .build();
        userRepository.save(user);
        return Map.of(
            "token", jwtUtil.generateToken(user.getEmail()),
            "name",  user.getName(),
            "email", user.getEmail(),
            "role",  user.getRole().name()
        );
    }

    public Map<String, Object> login(LoginRequest req) {
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                req.getEmail(), req.getPassword())
        );
        User user = userRepository.findByEmail(req.getEmail())
            .orElseThrow();
        return Map.of(
            "token", jwtUtil.generateToken(user.getEmail()),
            "name",  user.getName(),
            "email", user.getEmail(),
            "role",  user.getRole().name()
        );
    }
}

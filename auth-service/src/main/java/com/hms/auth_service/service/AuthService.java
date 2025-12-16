package com.hms.auth_service.service;

import com.hms.auth_service.config.JwtUtil;
import com.hms.auth_service.dto.JwtResponse;
import com.hms.auth_service.dto.LoginRequest;
import com.hms.auth_service.dto.RegisterRequest;
import com.hms.auth_service.entity.User;
import com.hms.auth_service.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class AuthService {
    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final JwtUtil jwt;

    public AuthService(UserRepository repo, PasswordEncoder encoder, JwtUtil jwt){
        this.repo = repo; this.encoder = encoder; this.jwt = jwt;
    }

    @Transactional
    public void register(RegisterRequest req){
        if (repo.existsByUsername(req.getUsername())) throw new RuntimeException("Username exists");
        if (repo.existsByEmail(req.getEmail())) throw new RuntimeException("Email exists");

        User u = new User();
        u.setUsername(req.getUsername());
        u.setPassword(encoder.encode(req.getPassword()));
        u.setEmail(req.getEmail());
        u.setPhone(req.getPhone());
        u.setAge(req.getAge());
        u.setRoles(Set.of(req.getRole()));
        repo.save(u);
    }

    public JwtResponse login(LoginRequest req){
        User u = repo.findByUsername(req.getUsername()).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        if (!encoder.matches(req.getPassword(), u.getPassword())) throw new RuntimeException("Invalid credentials");
        String token = jwt.generateToken(u.getUsername(), u.getRoles());
        return new JwtResponse(token, jwtExpiration(), u.getUsername(), u.getRoles());
    }

    private Long jwtExpiration(){
        // read from property if required; here return default one hour
        return 3600000L;
    }
}

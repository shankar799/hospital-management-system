package com.hms.auth_service.service;

import com.hms.auth_service.config.JwtUtil;
import com.hms.auth_service.dto.JwtResponse;
import com.hms.auth_service.dto.LoginRequest;
import com.hms.auth_service.dto.RegisterRequest;
import com.hms.auth_service.entity.User;
import com.hms.auth_service.enums.Role;
import com.hms.auth_service.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private UserRepository repo;

    @Mock
    private PasswordEncoder encoder;

    @Mock
    private JwtUtil jwt;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_success(){
        RegisterRequest req = new RegisterRequest();
        req.setUsername("john");
        req.setPassword("password123");
        req.setEmail("john@gmail.com");
        req.setPhone("9999999999");
        req.setAge(20);
        req.setRole(Role.ROLE_PATIENT);

        when(repo.existsByUsername("john")).thenReturn(false);
        when(repo.existsByEmail("john@gmail.com")).thenReturn(false);
        when(encoder.encode("password123")).thenReturn("ENCODED_PASS");

        authService.register(req);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(repo).save(captor.capture());

        User saved = captor.getValue();
        assertEquals("john",saved.getUsername());
        assertEquals("ENCODED_PASS",saved.getPassword());
        assertEquals("john@gmail.com",saved.getEmail());
        assertEquals(Set.of(Role.ROLE_PATIENT),saved.getRoles());
    }

    @Test
    void register_fails_whenUserNameExists(){
        RegisterRequest req = new RegisterRequest();
        req.setUsername("john");
        req.setEmail("john@gmail.com");

        when(repo.existsByUsername("john")).thenReturn(true);
        RuntimeException ex = assertThrows(RuntimeException.class, ()->authService.register(req));
        assertEquals("Username exists",ex.getMessage());
    }

    @Test
    void register_fails_whenEmailExists(){
        RegisterRequest req = new RegisterRequest();
        req.setUsername("john");
        req.setEmail("john@gmail.com");

        when(repo.existsByUsername("john")).thenReturn(false);
        when(repo.existsByEmail("john@gmail.com")).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class,()->authService.register(req));
        assertEquals("Email exists",ex.getMessage());
    }

    @Test
    void login_success(){
        LoginRequest req = new LoginRequest();
        req.setUsername("john");
        req.setPassword("123456");

        User user = new User();
        user.setUsername("john");
        user.setPassword("ENCODED");
        user.setRoles(Set.of(Role.ROLE_PATIENT));

        when(repo.findByUsername("john")).thenReturn(Optional.of(user));
        when(encoder.matches("123456","ENCODED")).thenReturn(true);
        when(jwt.generateToken("john",Set.of(Role.ROLE_PATIENT))).thenReturn("TOKEN123");

        JwtResponse res = authService.login(req);

        assertNotNull(res);
        assertEquals("TOKEN123",res.getToken());
        assertEquals("john", res.getUsername());
        assertEquals(Set.of(Role.ROLE_PATIENT),res.getRoles());
        assertEquals("Bearer", res.getType());
        assertEquals(3600000L, res.getExpiresIn());
    }

    @Test
    void login_fails_userNotFound(){
        LoginRequest req = new LoginRequest();
        req.setUsername("john");

        when(repo.findByUsername("john")).thenReturn(Optional.empty());
        assertThrows(UsernameNotFoundException.class, ()->authService.login(req));
    }

    @Test
    void login_fail_invalidPassword(){
        LoginRequest req = new LoginRequest();
        req.setUsername("john");
        req.setPassword("wrongpass");

        User user = new User();
        user.setUsername("john");
        user.setPassword("ENCODED");

        when(repo.findByUsername("john")).thenReturn(Optional.of(user));
        when(encoder.matches("wrongpass","ENCODED")).thenReturn(false);

        assertThrows(RuntimeException.class,()->authService.login(req));
    }


}

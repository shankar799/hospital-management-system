package com.hms.auth_service.service;

import com.hms.auth_service.entity.User;
import com.hms.auth_service.enums.Role;
import com.hms.auth_service.repository.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository repo;

    @InjectMocks
    private CustomUserDetailsService service;

    @Test
    void loadUserByUserName_success(){
        User user = new User();
        user.setUsername("john");
        user.setPassword("encodedPass");
        user.setEnabled(true);
        user.setRoles(Set.of(Role.ROLE_ADMIN));

        when(repo.findByUsername("john")).thenReturn(Optional.of(user));

        UserDetails result = service.loadUserByUsername("john");
        assertEquals("john",result.getUsername());
        assertEquals("encodedPass", result.getPassword());
        assertTrue(result.isEnabled());
        assertTrue(result.getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_ADMIN")));
        verify(repo, times(1)).findByUsername("john");

    }

    @Test
    void loadUserByUsername_notFound() {
        when(repo.findByUsername("unknown")).thenReturn(Optional.empty());

        assertThrows(
                UsernameNotFoundException.class,
                () -> service.loadUserByUsername("unknown")
        );

        verify(repo, times(1)).findByUsername("unknown");
    }
}

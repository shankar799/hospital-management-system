package com.hms.auth_service.config;

import com.hms.auth_service.entity.User;
import com.hms.auth_service.service.CustomUserDetailsService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class JwtAuthFilterTest {
    private JwtUtil jwtUtil;
    private CustomUserDetailsService uds;
    private JwtAuthFilter filter;

    private HttpServletRequest req;
    private HttpServletResponse res;
    private FilterChain chain;

    @BeforeEach
    void setUp() {
        jwtUtil = mock(JwtUtil.class);
        uds = mock(CustomUserDetailsService.class);
        filter = new JwtAuthFilter(jwtUtil, uds);

        req = mock(HttpServletRequest.class);
        res = mock(HttpServletResponse.class);
        chain = mock(FilterChain.class);

        SecurityContextHolder.clearContext();
    }

    // ============================
    // 1. shouldNotFilter
    // ============================
    @Test
    void shouldNotFilter_authEndpoints() {
        when(req.getServletPath()).thenReturn("/auth/login");
        assertTrue(filter.shouldNotFilter(req));
    }

    @Test
    void shouldNotFilter_actuatorEndpoints() {
        when(req.getServletPath()).thenReturn("/actuator/health");
        assertTrue(filter.shouldNotFilter(req));
    }

    @Test
    void shouldFilter_otherEndpoints() {
        when(req.getServletPath()).thenReturn("/patients/list");
        assertFalse(filter.shouldNotFilter(req));
    }

    // ============================
    // 2. No Authorization header
    // ============================
    @Test
    void doFilterInternal_noHeader_shouldNotAuthenticate() throws Exception {
        when(req.getHeader("Authorization")).thenReturn(null);

        filter.doFilterInternal(req, res, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(chain).doFilter(req, res);
    }

    // ============================
    // 3. Invalid token
    // ============================
    @Test
    void doFilterInternal_invalidToken_shouldNotAuthenticate() throws Exception {
        when(req.getHeader("Authorization")).thenReturn("Bearer badtoken");
        when(jwtUtil.parseClaims("badtoken")).thenThrow(new JwtException("Invalid"));

        filter.doFilterInternal(req, res, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(chain).doFilter(req, res);
    }

    // ============================
    // 4. Valid token → authenticate
    // ============================
    @Test
    void doFilterInternal_validToken_shouldAuthenticate() throws Exception {

        // HEADER SETUP
        when(req.getHeader("Authorization")).thenReturn("Bearer token123");

        // JWT CLAIMS SETUP
        Claims claims = mock(Claims.class);
        when(jwtUtil.parseClaims("token123")).thenReturn(claims);
        when(claims.getSubject()).thenReturn("john");

        // USER DETAILS SETUP
        UserDetails ud = new org.springframework.security.core.userdetails.User(
                "john",
                "pass",
                Collections.emptyList()
        );
        when(uds.loadUserByUsername("john")).thenReturn(ud);

        filter.doFilterInternal(req, res, chain);

        // ASSERT AUTHENTICATION SET
        var auth = SecurityContextHolder.getContext().getAuthentication();

        assertNotNull(auth);
        assertEquals("john", auth.getName());
        assertTrue(auth instanceof UsernamePasswordAuthenticationToken);

        verify(chain).doFilter(req, res);
    }

    // ============================
    // 5. User already authenticated → skip loading user
    // ============================
    @Test
    void doFilterInternal_userAlreadyAuthenticated_shouldNotReloadUser() throws Exception {

        // Set authentication already present
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("already", null, Collections.emptyList())
        );

        when(req.getHeader("Authorization")).thenReturn("Bearer token123");

        // Even if token is valid, should NOT load user again
        Claims claims = mock(Claims.class);
        when(jwtUtil.parseClaims("token123")).thenReturn(claims);
        when(claims.getSubject()).thenReturn("john");

        filter.doFilterInternal(req, res, chain);

        // Ensure loadUserByUsername was NOT called
        verify(uds, never()).loadUserByUsername(any());

        verify(chain).doFilter(req, res);
    }
}

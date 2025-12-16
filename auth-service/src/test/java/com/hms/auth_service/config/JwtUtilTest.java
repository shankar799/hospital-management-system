package com.hms.auth_service.config;



import com.hms.auth_service.enums.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.lang.reflect.Field;
import java.security.SignatureException;
import java.util.Date;
import java.util.Set;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

public class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setup() throws Exception {
        jwtUtil = new JwtUtil();

        // Inject secret
        Field secretField = JwtUtil.class.getDeclaredField("secret");
        secretField.setAccessible(true);
        secretField.set(jwtUtil, "VeryLongSecretKeyForJWTTesting1234567890");

        // Inject expiration (5 minutes)
        Field expField = JwtUtil.class.getDeclaredField("expirationMs");
        expField.setAccessible(true);
        expField.set(jwtUtil, 300000);
    }

    @Test
    void generateToken_shouldReturnValidToken() {
        String token = jwtUtil.generateToken("john", Set.of(Role.ROLE_ADMIN));

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void parseClaims_shouldReturnCorrectClaims() {
        String token = jwtUtil.generateToken("john", Set.of(Role.ROLE_DOCTOR, Role.ROLE_ADMIN));

        Claims claims = jwtUtil.parseClaims(token);

        assertEquals("john", claims.getSubject());
        assertTrue(claims.get("roles").toString().contains("ROLE_ADMIN"));
        assertTrue(claims.get("roles").toString().contains("ROLE_DOCTOR"));

        assertNotNull(claims.getIssuedAt());
        assertNotNull(claims.getExpiration());
    }

    @Test
    void generateToken_shouldSetFutureExpiry() {
        String token = jwtUtil.generateToken("john", Set.of(Role.ROLE_PATIENT));

        Claims claims = jwtUtil.parseClaims(token);

        assertTrue(claims.getExpiration().after(claims.getIssuedAt()));
    }

    @Test
    void parseClaims_shouldThrowExceptionForInvalidToken() {
        assertThrows(io.jsonwebtoken.MalformedJwtException.class,
                () -> jwtUtil.parseClaims("invalid.token.value"));
    }

    @Test
    void parseClaims_shouldThrowExceptionForEmptyToken() {
        assertThrows(Exception.class,
                () -> jwtUtil.parseClaims(""));
    }

    @Test
    void parseClaims_shouldThrowExpiredExceptionForPastToken() throws Exception {

        // Create a token that expired 1 sec ago
        Field expField = JwtUtil.class.getDeclaredField("expirationMs");
        expField.setAccessible(true);
        expField.set(jwtUtil, -1000);

        String token = jwtUtil.generateToken("john", Set.of(Role.ROLE_ADMIN));

        assertThrows(ExpiredJwtException.class,
                () -> jwtUtil.parseClaims(token));
    }

}
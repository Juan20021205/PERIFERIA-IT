package com.periferia.credibanco.card.backend.security.jwt;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import com.periferia.credibanco.card.backend.util.JwtTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtTokenProviderTest {

    private JwtKeyProvider keyProvider;
    private JwtTokenProvider tokenProvider;

    @BeforeEach
    void setUp() {
        keyProvider = Mockito.mock(JwtKeyProvider.class);
        tokenProvider = new JwtTokenProvider();
        tokenProvider.setKeyProvider(keyProvider);
    }

    @Test
    void generateToken_ShouldReturnNonEmptyString() {
        Mockito.when(keyProvider.getSigningKey()).thenReturn(JwtTestUtils.getTestKey());
        String token = tokenProvider.generateToken("test-client");
        assertThat(token).isNotNull().isNotEmpty();
    }

    @Test
    void validateToken_ShouldReturnTrue_ForValidToken() {
        Mockito.when(keyProvider.getSigningKey()).thenReturn(JwtTestUtils.getTestKey());
        String token = tokenProvider.generateToken("test-client");
        boolean valid = tokenProvider.validateToken(token);
        assertThat(valid).isTrue();
    }

    @Test
    void validateToken_ShouldReturnFalse_ForInvalidToken() {
        Mockito.when(keyProvider.getSigningKey()).thenReturn(JwtTestUtils.getTestKey());
        boolean valid = tokenProvider.validateToken("invalid-token");
        assertThat(valid).isFalse();
    }

    @Test
    void getSubject_ShouldReturnClientId_ForValidToken() {
        Mockito.when(keyProvider.getSigningKey()).thenReturn(JwtTestUtils.getTestKey());
        String token = tokenProvider.generateToken("test-client");
        String subject = tokenProvider.getSubject(token);
        assertThat(subject).isEqualTo("test-client");
    }

    @Test
    void getSubject_ShouldThrowException_ForInvalidToken() {
        Mockito.when(keyProvider.getSigningKey()).thenReturn(JwtTestUtils.getTestKey());
        assertThrows(JwtException.class, () -> tokenProvider.getSubject("invalid-token"));
    }
}

package com.periferia.credibanco.card.backend.config;

import com.periferia.credibanco.card.backend.security.jwt.JwtAuthFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(SecurityConfigTestHelper.class)
class SecurityConfigUnitTest {

    @MockitoBean
    private JwtAuthFilter jwtAuthFilter;

    @Autowired
    private SecurityFilterChain filterChain;

    @Test
    void securityFilterChain_ShouldBeCreated() {
        assertThat(filterChain)
                .as("El SecurityFilterChain debe crearse correctamente en el contexto de Spring")
                .isNotNull();
    }
}

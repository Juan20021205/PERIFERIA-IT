package com.periferia.credibanco.card.backend.security.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.mockito.Mockito.*;

class JwtAuthFilterTest {

    private JwtTokenProvider tokenProvider;
    private JwtAuthFilter filter;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private FilterChain chain;

    @BeforeEach
    void setUp() {
        tokenProvider = mock(JwtTokenProvider.class);
        filter = new JwtAuthFilter();
        filter.setJwtProvider(tokenProvider);

        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        chain = mock(FilterChain.class);

        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldNotFilter_ReturnsTrue_ForPublicEndpoints() {
        when(request.getServletPath()).thenReturn("/api/token/generate");
        assert(filter.shouldNotFilter(request));

        when(request.getServletPath()).thenReturn("/api/ping");
        assert(filter.shouldNotFilter(request));
    }

    @Test
    void doFilterInternal_ShouldAuthenticate_WithValidToken() throws Exception {
        when(request.getServletPath()).thenReturn("/api/cards");
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(tokenProvider.validateToken("valid-token")).thenReturn(true);
        when(tokenProvider.getSubject("valid-token")).thenReturn("user123");

        filter.doFilterInternal(request, response, chain);

        assert(SecurityContextHolder.getContext().getAuthentication() != null);
        verify(chain, times(1)).doFilter(request, response);
    }

    @Test
    void doFilterInternal_ShouldNotAuthenticate_WithInvalidToken() throws Exception {
        when(request.getServletPath()).thenReturn("/api/cards");
        when(request.getHeader("Authorization")).thenReturn("Bearer invalid-token");
        when(tokenProvider.validateToken("invalid-token")).thenReturn(false);

        filter.doFilterInternal(request, response, chain);

        assert(SecurityContextHolder.getContext().getAuthentication() == null);
        verify(chain, times(1)).doFilter(request, response);
    }

    @Test
    void doFilterInternal_ShouldSkipFilter_ForPublicEndpoints() throws Exception {
        when(request.getServletPath()).thenReturn("/api/token/generate");

        filter.doFilterInternal(request, response, chain);

        assert(SecurityContextHolder.getContext().getAuthentication() == null);
        verify(chain, times(1)).doFilter(request, response);
    }
}

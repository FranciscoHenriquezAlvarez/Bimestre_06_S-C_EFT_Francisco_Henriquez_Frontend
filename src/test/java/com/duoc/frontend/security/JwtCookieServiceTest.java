package com.duoc.frontend.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseCookie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JwtCookieServiceTest {

    private final JwtCookieService service = new JwtCookieService("AUTH_TOKEN", false, 3600, "Lax");

    @Test
    void shouldCreateAuthCookieAndExtractToken() {
        ResponseCookie cookie = service.createAuthCookie("abc123");

        assertEquals("AUTH_TOKEN", cookie.getName());
        assertEquals("abc123", cookie.getValue());
        assertTrue(cookie.isHttpOnly());

        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getCookies()).thenReturn(new Cookie[]{
                new Cookie("AUTH_TOKEN", "abc123")
        });

        assertEquals("abc123", service.extractToken(request));
    }

    @Test
    void shouldReturnNullWhenTokenCookieDoesNotExist() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getCookies()).thenReturn(null);

        assertNull(service.extractToken(request));
    }
}
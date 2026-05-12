package com.duoc.frontend.controller;

import com.duoc.frontend.dto.request.LoginRequest;
import com.duoc.frontend.dto.response.LoginResponse;
import com.duoc.frontend.security.JwtCookieService;
import com.duoc.frontend.service.BackendApiService;
import com.duoc.frontend.service.BackendServiceException;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.http.ResponseCookie;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private BackendApiService backendApiService;

    @Mock
    private JwtCookieService jwtCookieService;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldRenderLoginPageForAnonymousUser() {
        AuthController controller = new AuthController(backendApiService, jwtCookieService);
        ExtendedModelMap model = new ExtendedModelMap();
        AnonymousAuthenticationToken authentication =
                new AnonymousAuthenticationToken("key", "anonymous", AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS"));

        String view = controller.loginPage(authentication, new MockHttpServletRequest(), model);

        assertEquals("login", view);
        assertNotNull(model.get("loginRequest"));
    }

    @Test
    void shouldRedirectAuthenticatedUserAwayFromLogin() {
        AuthController controller = new AuthController(backendApiService, jwtCookieService);
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken("francisco", "token", AuthorityUtils.createAuthorityList("ROLE_USER"));

        assertEquals("redirect:/dashboard", controller.loginPage(authentication, new MockHttpServletRequest(), new ExtendedModelMap()));
    }

    @Test
    void shouldLoginAndCreateCookieOnSuccess() {
        AuthController controller = new AuthController(backendApiService, jwtCookieService);
        LoginRequest loginRequest = new LoginRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        ExtendedModelMap model = new ExtendedModelMap();
        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setToken("jwt-token");
        ResponseCookie cookie = ResponseCookie.from("FRONTEND_AUTH_TOKEN", "jwt-token").path("/").build();

        when(backendApiService.login(loginRequest)).thenReturn(loginResponse);
        when(jwtCookieService.createAuthCookie("jwt-token")).thenReturn(cookie);

        String view = controller.doLogin(loginRequest, response, model);

        assertEquals("redirect:/dashboard", view);
        assertEquals(cookie.toString(), response.getHeader(HttpHeaders.SET_COOKIE));
    }

    @Test
    void shouldReturnLoginWithErrorWhenBackendRejectsCredentials() {
        AuthController controller = new AuthController(backendApiService, jwtCookieService);
        LoginRequest loginRequest = new LoginRequest();
        ExtendedModelMap model = new ExtendedModelMap();
        HttpServletResponse response = new MockHttpServletResponse();
        when(backendApiService.login(loginRequest))
                .thenThrow(new BackendServiceException(HttpStatus.UNAUTHORIZED, "Credenciales invalidas"));

        String view = controller.doLogin(loginRequest, response, model);

        assertEquals("login", view);
        assertEquals("Credenciales invalidas", model.get("errorMessage"));
    }

    @Test
    void shouldLogoutAndClearCookie() {
        AuthController controller = new AuthController(backendApiService, jwtCookieService);
        MockHttpServletResponse response = new MockHttpServletResponse();
        RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();
        ResponseCookie cookie = ResponseCookie.from("FRONTEND_AUTH_TOKEN", "").path("/").build();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("francisco", "token", AuthorityUtils.createAuthorityList("ROLE_USER"))
        );
        when(jwtCookieService.clearAuthCookie()).thenReturn(cookie);

        String view = controller.logout(response, redirectAttributes);

        assertEquals("redirect:/login", view);
        assertEquals(cookie.toString(), response.getHeader(HttpHeaders.SET_COOKIE));
        assertEquals("Sesion cerrada correctamente", redirectAttributes.getFlashAttributes().get("successMessage"));
        assertSame(null, SecurityContextHolder.getContext().getAuthentication());
        verify(jwtCookieService).clearAuthCookie();
    }
}

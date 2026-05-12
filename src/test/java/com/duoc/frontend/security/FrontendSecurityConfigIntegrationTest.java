package com.duoc.frontend.security;

import com.duoc.frontend.dto.request.LoginRequest;
import com.duoc.frontend.dto.response.LoginResponse;
import com.duoc.frontend.service.BackendApiService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FrontendSecurityConfigIntegrationTest {

    private static final String CONTENT_SECURITY_POLICY =
            "default-src 'self'; img-src 'self' https://placehold.co data:; style-src 'self'; " +
                    "script-src 'self'; object-src 'none'; frame-ancestors 'none'; form-action 'self'";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BackendApiService backendApiService;

    @BeforeEach
    void setUp() {
        reset(backendApiService);
        when(backendApiService.getCatalog(any(), any(), any(), any())).thenReturn(List.of());
        when(backendApiService.getPatients(any())).thenReturn(List.of());
        when(backendApiService.getAppointments(any())).thenReturn(List.of());
        when(backendApiService.getInvoices(any())).thenReturn(List.of());
        when(backendApiService.getAdoptionRecords(any())).thenReturn(List.of());
    }

    @Test
    void shouldRenderLoginWithCsrfTokenAndSecurityHeaders() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Security-Policy", CONTENT_SECURITY_POLICY))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("XSRF-TOKEN=")))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("Path=/")))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("HttpOnly")))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("SameSite=Lax")))
                .andExpect(content().string(containsString("action=\"/login\"")))
                .andExpect(content().string(containsString("name=\"_csrf\"")));
    }

    @Test
    void shouldRejectLoginPostWithoutCsrfToken() throws Exception {
        mockMvc.perform(post("/login")
                        .param("username", "admin")
                        .param("password", "1234"))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldKeepLoginFlowWorkingWithValidCsrfToken() throws Exception {
        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setToken("jwt-token");
        when(backendApiService.login(any(LoginRequest.class))).thenReturn(loginResponse);

        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "admin")
                        .param("password", "1234"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("FRONTEND_AUTH_TOKEN=jwt-token")));
    }

    @Test
    void shouldAddContentSecurityPolicyToPublicRoutes() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Content-Security-Policy", CONTENT_SECURITY_POLICY));

        mockMvc.perform(get("/adoption/catalog"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Security-Policy", CONTENT_SECURITY_POLICY));
    }

    @Test
    @org.springframework.security.test.context.support.WithMockUser(username = "admin", roles = "USER")
    void shouldRenderDashboardLogoutFormWithCsrfToken() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("action=\"/logout\"")))
                .andExpect(content().string(containsString("name=\"_csrf\"")));
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class TestConfig {

        @Bean
        @Primary
        BackendApiService backendApiService() {
            return mock(BackendApiService.class);
        }
    }
}

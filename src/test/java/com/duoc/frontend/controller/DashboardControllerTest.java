package com.duoc.frontend.controller;

import com.duoc.frontend.dto.response.AdoptionPetResponse;
import com.duoc.frontend.dto.response.AdoptionResponse;
import com.duoc.frontend.dto.response.AppointmentResponse;
import com.duoc.frontend.dto.response.InvoiceResponse;
import com.duoc.frontend.dto.response.PatientResponse;
import com.duoc.frontend.security.JwtCookieService;
import com.duoc.frontend.service.BackendApiService;
import com.duoc.frontend.service.BackendServiceException;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.ui.ExtendedModelMap;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardControllerTest {

    @Mock
    private BackendApiService backendApiService;

    @Mock
    private JwtCookieService jwtCookieService;

    @Test
    void shouldLoadDashboardCountsWhenBackendResponds() {
        DashboardController controller = new DashboardController(backendApiService, jwtCookieService);
        MockHttpServletRequest request = new MockHttpServletRequest();
        ExtendedModelMap model = new ExtendedModelMap();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");
        when(backendApiService.getPatients("token-123")).thenReturn(List.of(new PatientResponse(), new PatientResponse()));
        when(backendApiService.getAppointments("token-123")).thenReturn(List.of(new AppointmentResponse()));
        when(backendApiService.getInvoices("token-123")).thenReturn(List.of(new InvoiceResponse(), new InvoiceResponse(), new InvoiceResponse()));
        when(backendApiService.getCatalog(null, null, null, null)).thenReturn(List.of(new AdoptionPetResponse()));
        when(backendApiService.getAdoptionRecords("token-123")).thenReturn(List.of(new AdoptionResponse(), new AdoptionResponse()));

        String view = controller.dashboard(request, model);

        assertEquals("dashboard", view);
        assertEquals(2, model.get("patientsCount"));
        assertEquals(1, model.get("appointmentsCount"));
        assertEquals(3, model.get("invoicesCount"));
        assertEquals(1, model.get("catalogCount"));
        assertEquals(2, model.get("adoptionRecordsCount"));
    }

    @Test
    void shouldRedirectToLoginWhenDashboardGetsUnauthorizedError() {
        DashboardController controller = new DashboardController(backendApiService, jwtCookieService);
        HttpServletRequest request = new MockHttpServletRequest();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");
        when(backendApiService.getPatients("token-123"))
                .thenThrow(new BackendServiceException(HttpStatus.UNAUTHORIZED, "Token vencido"));

        assertEquals("redirect:/login", controller.dashboard(request, new ExtendedModelMap()));
    }

    @Test
    void shouldReturnDashboardWithErrorMessageForNonUnauthorizedFailure() {
        DashboardController controller = new DashboardController(backendApiService, jwtCookieService);
        HttpServletRequest request = new MockHttpServletRequest();
        ExtendedModelMap model = new ExtendedModelMap();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");
        when(backendApiService.getPatients("token-123"))
                .thenThrow(new BackendServiceException(HttpStatus.BAD_REQUEST, "No se pudo cargar"));

        String view = controller.dashboard(request, model);

        assertEquals("dashboard", view);
        assertEquals("No se pudo cargar", model.get("errorMessage"));
    }
}

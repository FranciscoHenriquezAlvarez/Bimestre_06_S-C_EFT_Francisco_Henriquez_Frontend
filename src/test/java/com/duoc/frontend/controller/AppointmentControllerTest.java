package com.duoc.frontend.controller;

import com.duoc.frontend.dto.request.AppointmentRequest;
import com.duoc.frontend.dto.response.AppointmentResponse;
import com.duoc.frontend.dto.response.PatientResponse;
import com.duoc.frontend.security.JwtCookieService;
import com.duoc.frontend.service.BackendApiService;
import com.duoc.frontend.service.BackendServiceException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppointmentControllerTest {

    @Mock
    private BackendApiService backendApiService;

    @Mock
    private JwtCookieService jwtCookieService;

    @Test
    void shouldRenderAppointmentsListOnSuccess() {
        AppointmentController controller = new AppointmentController(backendApiService, jwtCookieService);
        MockHttpServletRequest request = new MockHttpServletRequest();
        ExtendedModelMap model = new ExtendedModelMap();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");
        when(backendApiService.getAppointments("token-123")).thenReturn(List.of(new AppointmentResponse()));

        String view = controller.appointments(request, model);

        assertEquals("appointments/list", view);
        assertEquals(1, ((List<?>) model.get("appointments")).size());
    }

    @Test
    void shouldHandleUnauthorizedAndFunctionalErrorsWhenListingAppointments() {
        AppointmentController controller = new AppointmentController(backendApiService, jwtCookieService);
        MockHttpServletRequest request = new MockHttpServletRequest();
        ExtendedModelMap errorModel = new ExtendedModelMap();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");
        when(backendApiService.getAppointments("token-123"))
                .thenThrow(new BackendServiceException(HttpStatus.UNAUTHORIZED, "Token vencido"))
                .thenThrow(new BackendServiceException(HttpStatus.BAD_REQUEST, "No disponible"));

        assertEquals("redirect:/login", controller.appointments(request, new ExtendedModelMap()));

        String errorView = controller.appointments(request, errorModel);
        assertEquals("appointments/list", errorView);
        assertEquals(List.of(), errorModel.get("appointments"));
        assertEquals("No disponible", errorModel.get("errorMessage"));
    }

    @Test
    void shouldRenderNewAppointmentFormWithPatients() {
        AppointmentController controller = new AppointmentController(backendApiService, jwtCookieService);
        MockHttpServletRequest request = new MockHttpServletRequest();
        ExtendedModelMap model = new ExtendedModelMap();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");
        when(backendApiService.getPatients("token-123")).thenReturn(List.of(new PatientResponse()));

        String view = controller.newAppointment(request, model);

        assertEquals("appointments/form", view);
        assertEquals(1, ((List<?>) model.get("patients")).size());
        assertNotNull(model.get("appointmentRequest"));
    }

    @Test
    void shouldHandleErrorsWhenLoadingNewAppointmentForm() {
        AppointmentController controller = new AppointmentController(backendApiService, jwtCookieService);
        MockHttpServletRequest request = new MockHttpServletRequest();
        ExtendedModelMap errorModel = new ExtendedModelMap();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");
        when(backendApiService.getPatients("token-123"))
                .thenThrow(new BackendServiceException(HttpStatus.UNAUTHORIZED, "Token vencido"))
                .thenThrow(new BackendServiceException(HttpStatus.BAD_REQUEST, "No disponible"));

        assertEquals("redirect:/login", controller.newAppointment(request, new ExtendedModelMap()));

        String view = controller.newAppointment(request, errorModel);
        assertEquals("appointments/form", view);
        assertEquals(List.of(), errorModel.get("patients"));
        assertEquals("No disponible", errorModel.get("errorMessage"));
        assertNotNull(errorModel.get("appointmentRequest"));
    }

    @Test
    void shouldCreateAppointmentAndRedirectOnSuccess() {
        AppointmentController controller = new AppointmentController(backendApiService, jwtCookieService);
        AppointmentRequest appointmentRequest = new AppointmentRequest();
        MockHttpServletRequest request = new MockHttpServletRequest();
        RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");

        String view = controller.createAppointment(appointmentRequest, request, redirectAttributes);

        assertEquals("redirect:/appointments", view);
        assertEquals("Cita creada correctamente", redirectAttributes.getFlashAttributes().get("successMessage"));
    }

    @Test
    void shouldHandleUnauthorizedAndBusinessErrorWhenCreatingAppointment() {
        AppointmentController controller = new AppointmentController(backendApiService, jwtCookieService);
        AppointmentRequest appointmentRequest = new AppointmentRequest();
        MockHttpServletRequest request = new MockHttpServletRequest();
        RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");
        when(backendApiService.createAppointment("token-123", appointmentRequest))
                .thenThrow(new BackendServiceException(HttpStatus.UNAUTHORIZED, "Token vencido"))
                .thenThrow(new BackendServiceException(HttpStatus.BAD_REQUEST, "Datos invalidos"));

        assertEquals("redirect:/login", controller.createAppointment(appointmentRequest, request, new RedirectAttributesModelMap()));

        String view = controller.createAppointment(appointmentRequest, request, redirectAttributes);
        assertEquals("redirect:/appointments/new", view);
        assertEquals("Datos invalidos", redirectAttributes.getFlashAttributes().get("errorMessage"));
        assertEquals(appointmentRequest, redirectAttributes.getFlashAttributes().get("appointmentRequest"));
    }
}

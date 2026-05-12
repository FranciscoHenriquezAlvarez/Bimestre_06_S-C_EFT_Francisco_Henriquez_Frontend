package com.duoc.frontend.controller;

import com.duoc.frontend.dto.request.PatientRequest;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatientControllerTest {

    @Mock
    private BackendApiService backendApiService;

    @Mock
    private JwtCookieService jwtCookieService;

    @Test
    void shouldRenderPatientsListOnSuccess() {
        PatientController controller = new PatientController(backendApiService, jwtCookieService);
        MockHttpServletRequest request = new MockHttpServletRequest();
        ExtendedModelMap model = new ExtendedModelMap();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");
        when(backendApiService.getPatients("token-123")).thenReturn(List.of(new PatientResponse()));

        String view = controller.patients(request, model);

        assertEquals("patients/list", view);
        assertEquals(1, ((List<?>) model.get("patients")).size());
    }

    @Test
    void shouldRedirectPatientsToLoginWhenUnauthorized() {
        PatientController controller = new PatientController(backendApiService, jwtCookieService);
        HttpServletRequest request = new MockHttpServletRequest();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");
        when(backendApiService.getPatients("token-123"))
                .thenThrow(new BackendServiceException(HttpStatus.UNAUTHORIZED, "Token vencido"));

        assertEquals("redirect:/login", controller.patients(request, new ExtendedModelMap()));
    }

    @Test
    void shouldKeepPatientsViewWithErrorWhenBackendFails() {
        PatientController controller = new PatientController(backendApiService, jwtCookieService);
        HttpServletRequest request = new MockHttpServletRequest();
        ExtendedModelMap model = new ExtendedModelMap();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");
        when(backendApiService.getPatients("token-123"))
                .thenThrow(new BackendServiceException(HttpStatus.BAD_REQUEST, "No disponible"));

        String view = controller.patients(request, model);

        assertEquals("patients/list", view);
        assertEquals(List.of(), model.get("patients"));
        assertEquals("No disponible", model.get("errorMessage"));
    }

    @Test
    void shouldRenderNewPatientForm() {
        PatientController controller = new PatientController(backendApiService, jwtCookieService);
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.newPatient(model);

        assertEquals("patients/form", view);
        assertNotNull(model.get("patientRequest"));
    }

    @Test
    void shouldCreatePatientAndRedirectOnSuccess() {
        PatientController controller = new PatientController(backendApiService, jwtCookieService);
        PatientRequest patientRequest = new PatientRequest();
        MockHttpServletRequest request = new MockHttpServletRequest();
        RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");

        String view = controller.createPatient(patientRequest, request, redirectAttributes);

        assertEquals("redirect:/patients", view);
        assertEquals("Paciente registrado correctamente", redirectAttributes.getFlashAttributes().get("successMessage"));
    }

    @Test
    void shouldRedirectCreatePatientToLoginWhenUnauthorized() {
        PatientController controller = new PatientController(backendApiService, jwtCookieService);
        PatientRequest patientRequest = new PatientRequest();
        HttpServletRequest request = new MockHttpServletRequest();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");
        when(backendApiService.createPatient("token-123", patientRequest))
                .thenThrow(new BackendServiceException(HttpStatus.UNAUTHORIZED, "Token vencido"));

        assertEquals("redirect:/login", controller.createPatient(patientRequest, request, new RedirectAttributesModelMap()));
    }

    @Test
    void shouldReturnToNewPatientFormWhenBackendFails() {
        PatientController controller = new PatientController(backendApiService, jwtCookieService);
        PatientRequest patientRequest = new PatientRequest();
        MockHttpServletRequest request = new MockHttpServletRequest();
        RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");
        when(backendApiService.createPatient("token-123", patientRequest))
                .thenThrow(new BackendServiceException(HttpStatus.BAD_REQUEST, "Datos invalidos"));

        String view = controller.createPatient(patientRequest, request, redirectAttributes);

        assertEquals("redirect:/patients/new", view);
        assertEquals("Datos invalidos", redirectAttributes.getFlashAttributes().get("errorMessage"));
        assertEquals(patientRequest, redirectAttributes.getFlashAttributes().get("patientRequest"));
    }
}

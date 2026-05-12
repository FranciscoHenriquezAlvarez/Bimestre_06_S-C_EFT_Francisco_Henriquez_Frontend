package com.duoc.frontend.controller;

import com.duoc.frontend.dto.request.InvoiceFromAppointmentRequest;
import com.duoc.frontend.dto.response.AppointmentResponse;
import com.duoc.frontend.dto.response.CareResponse;
import com.duoc.frontend.dto.response.InvoiceResponse;
import com.duoc.frontend.dto.response.MedicationResponse;
import com.duoc.frontend.security.JwtCookieService;
import com.duoc.frontend.service.BackendApiService;
import com.duoc.frontend.service.BackendServiceException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InvoiceControllerTest {

    @Mock
    private BackendApiService backendApiService;

    @Mock
    private JwtCookieService jwtCookieService;

    @Test
    void shouldRenderInvoicesWithoutAppointmentFilter() {
        InvoiceController controller = new InvoiceController(backendApiService, jwtCookieService);
        MockHttpServletRequest request = new MockHttpServletRequest();
        ExtendedModelMap model = new ExtendedModelMap();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");
        when(backendApiService.getInvoices("token-123")).thenReturn(List.of(new InvoiceResponse()));

        String view = controller.invoices(null, request, model);

        assertEquals("invoices/list", view);
        assertEquals(null, model.get("appointmentId"));
        assertEquals(1, ((List<?>) model.get("invoices")).size());
    }

    @Test
    void shouldRenderInvoicesFilteredByAppointment() {
        InvoiceController controller = new InvoiceController(backendApiService, jwtCookieService);
        MockHttpServletRequest request = new MockHttpServletRequest();
        ExtendedModelMap model = new ExtendedModelMap();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");
        when(backendApiService.getInvoicesByAppointment("token-123", 11L)).thenReturn(List.of(new InvoiceResponse()));

        String view = controller.invoices(11L, request, model);

        assertEquals("invoices/list", view);
        assertEquals(11L, model.get("appointmentId"));
        assertEquals(1, ((List<?>) model.get("invoices")).size());
    }

    @Test
    void shouldRenderInvoicesListWithErrorOrRedirectOnUnauthorized() {
        InvoiceController controller = new InvoiceController(backendApiService, jwtCookieService);
        MockHttpServletRequest request = new MockHttpServletRequest();
        ExtendedModelMap model = new ExtendedModelMap();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");
        when(backendApiService.getInvoices("token-123"))
                .thenThrow(new BackendServiceException(HttpStatus.UNAUTHORIZED, "Token vencido"))
                .thenThrow(new BackendServiceException(HttpStatus.BAD_REQUEST, "No disponible"));

        assertEquals("redirect:/login", controller.invoices(null, request, new ExtendedModelMap()));

        String view = controller.invoices(null, request, model);
        assertEquals("invoices/list", view);
        assertEquals(List.of(), model.get("invoices"));
        assertEquals("No disponible", model.get("errorMessage"));
    }

    @Test
    void shouldRenderInvoiceDetailAndRedirectWhenUnauthorized() {
        InvoiceController controller = new InvoiceController(backendApiService, jwtCookieService);
        MockHttpServletRequest request = new MockHttpServletRequest();
        ExtendedModelMap model = new ExtendedModelMap();
        InvoiceResponse invoiceResponse = new InvoiceResponse();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");
        when(backendApiService.getInvoiceById("token-123", 15L)).thenReturn(invoiceResponse);

        String successView = controller.invoiceDetail(15L, request, model);
        assertEquals("invoices/detail", successView);
        assertEquals(invoiceResponse, model.get("invoice"));

        when(backendApiService.getInvoiceById("token-123", 16L))
                .thenThrow(new BackendServiceException(HttpStatus.UNAUTHORIZED, "Token vencido"));

        assertEquals("redirect:/login", controller.invoiceDetail(16L, request, new ExtendedModelMap()));
    }

    @Test
    void shouldRenderInvoiceDetailWithErrorMessageForBusinessError() {
        InvoiceController controller = new InvoiceController(backendApiService, jwtCookieService);
        MockHttpServletRequest request = new MockHttpServletRequest();
        ExtendedModelMap model = new ExtendedModelMap();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");
        when(backendApiService.getInvoiceById("token-123", 15L))
                .thenThrow(new BackendServiceException(HttpStatus.BAD_REQUEST, "No disponible"));

        String view = controller.invoiceDetail(15L, request, model);

        assertEquals("invoices/detail", view);
        assertEquals("No disponible", model.get("errorMessage"));
    }

    @Test
    void shouldDownloadPdfWithExpectedHeaders() {
        InvoiceController controller = new InvoiceController(backendApiService, jwtCookieService);
        MockHttpServletRequest request = new MockHttpServletRequest();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        byte[] pdf = "pdf".getBytes(StandardCharsets.UTF_8);

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");
        when(backendApiService.downloadInvoicePdf("token-123", 15L))
                .thenReturn(new ResponseEntity<>(pdf, headers, HttpStatus.OK));

        ResponseEntity<byte[]> response = controller.downloadInvoicePdf(15L, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(MediaType.APPLICATION_PDF, response.getHeaders().getContentType());
        assertEquals(pdf.length, response.getHeaders().getContentLength());
        assertEquals(ContentDisposition.attachment().filename("factura-15.pdf").build(), response.getHeaders().getContentDisposition());
        assertArrayEquals(pdf, response.getBody());
    }

    @Test
    void shouldReturnRedirectOrPlainTextWhenPdfDownloadFails() {
        InvoiceController controller = new InvoiceController(backendApiService, jwtCookieService);
        MockHttpServletRequest request = new MockHttpServletRequest();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");
        when(backendApiService.downloadInvoicePdf("token-123", 15L))
                .thenThrow(new BackendServiceException(HttpStatus.UNAUTHORIZED, "Token vencido"))
                .thenThrow(new BackendServiceException(HttpStatus.BAD_REQUEST, "PDF no disponible"));

        ResponseEntity<byte[]> unauthorized = controller.downloadInvoicePdf(15L, request);
        assertEquals(HttpStatus.FOUND, unauthorized.getStatusCode());
        assertEquals("/login", unauthorized.getHeaders().getFirst(HttpHeaders.LOCATION));

        ResponseEntity<byte[]> error = controller.downloadInvoicePdf(15L, request);
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        assertEquals(MediaType.TEXT_PLAIN, error.getHeaders().getContentType());
        assertEquals("PDF no disponible", new String(error.getBody(), StandardCharsets.UTF_8));
    }

    @Test
    void shouldRenderNewInvoiceFormWithBackendData() {
        InvoiceController controller = new InvoiceController(backendApiService, jwtCookieService);
        MockHttpServletRequest request = new MockHttpServletRequest();
        ExtendedModelMap model = new ExtendedModelMap();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");
        when(backendApiService.getAppointmentById("token-123", 11L)).thenReturn(new AppointmentResponse());
        when(backendApiService.getCares("token-123")).thenReturn(List.of(new CareResponse()));
        when(backendApiService.getMedications("token-123")).thenReturn(List.of(new MedicationResponse()));
        when(backendApiService.getInvoicesByAppointment("token-123", 11L)).thenReturn(List.of(new InvoiceResponse()));

        String view = controller.newInvoice(11L, request, model);

        assertEquals("invoices/form", view);
        assertNotNull(model.get("appointment"));
        assertEquals(1, ((List<?>) model.get("cares")).size());
        assertEquals(1, ((List<?>) model.get("medications")).size());
        assertEquals(1, ((List<?>) model.get("existingInvoices")).size());
        assertNotNull(model.get("invoiceRequest"));
    }

    @Test
    void shouldHandleUnauthorizedAndBusinessErrorWhenLoadingNewInvoiceForm() {
        InvoiceController controller = new InvoiceController(backendApiService, jwtCookieService);
        MockHttpServletRequest request = new MockHttpServletRequest();
        ExtendedModelMap model = new ExtendedModelMap();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");
        when(backendApiService.getAppointmentById("token-123", 11L))
                .thenThrow(new BackendServiceException(HttpStatus.UNAUTHORIZED, "Token vencido"))
                .thenThrow(new BackendServiceException(HttpStatus.BAD_REQUEST, "No disponible"));

        assertEquals("redirect:/login", controller.newInvoice(11L, request, new ExtendedModelMap()));

        String view = controller.newInvoice(11L, request, model);
        assertEquals("invoices/form", view);
        assertEquals("No disponible", model.get("errorMessage"));
        assertNotNull(model.get("invoiceRequest"));
    }

    @Test
    void shouldCreateInvoiceAndHandleFailures() {
        InvoiceController controller = new InvoiceController(backendApiService, jwtCookieService);
        InvoiceFromAppointmentRequest invoiceRequest = new InvoiceFromAppointmentRequest();
        MockHttpServletRequest request = new MockHttpServletRequest();
        RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");

        String successView = controller.createInvoice(11L, invoiceRequest, request, redirectAttributes);
        assertEquals("redirect:/invoices?appointmentId=11", successView);
        assertEquals("Factura creada correctamente", redirectAttributes.getFlashAttributes().get("successMessage"));

        when(backendApiService.createInvoice("token-123", 11L, invoiceRequest))
                .thenThrow(new BackendServiceException(HttpStatus.UNAUTHORIZED, "Token vencido"))
                .thenThrow(new BackendServiceException(HttpStatus.BAD_REQUEST, "Datos invalidos"));

        assertEquals("redirect:/login", controller.createInvoice(11L, invoiceRequest, request, new RedirectAttributesModelMap()));

        RedirectAttributesModelMap errorAttributes = new RedirectAttributesModelMap();
        String errorView = controller.createInvoice(11L, invoiceRequest, request, errorAttributes);
        assertEquals("redirect:/invoices/new/11", errorView);
        assertEquals("Datos invalidos", errorAttributes.getFlashAttributes().get("errorMessage"));
        assertEquals(invoiceRequest, errorAttributes.getFlashAttributes().get("invoiceRequest"));
    }
}

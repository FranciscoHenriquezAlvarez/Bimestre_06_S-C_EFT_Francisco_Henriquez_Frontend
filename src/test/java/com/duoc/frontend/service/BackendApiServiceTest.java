package com.duoc.frontend.service;

import com.duoc.frontend.dto.request.AdoptionPetRequest;
import com.duoc.frontend.dto.request.AdoptionRequest;
import com.duoc.frontend.dto.request.AppointmentRequest;
import com.duoc.frontend.dto.request.InvoiceFromAppointmentRequest;
import com.duoc.frontend.dto.request.LoginRequest;
import com.duoc.frontend.dto.request.PatientRequest;
import com.duoc.frontend.dto.response.AdoptionPetResponse;
import com.duoc.frontend.dto.response.AdoptionResponse;
import com.duoc.frontend.dto.response.ApiErrorResponse;
import com.duoc.frontend.dto.response.AppointmentResponse;
import com.duoc.frontend.dto.response.CareResponse;
import com.duoc.frontend.dto.response.InvoiceResponse;
import com.duoc.frontend.dto.response.LoginResponse;
import com.duoc.frontend.dto.response.MedicationResponse;
import com.duoc.frontend.dto.response.PatientResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BackendApiServiceTest {

    private static final String BASE_URL = "http://localhost:8180";

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private ObjectMapper objectMapper;

    @Captor
    private ArgumentCaptor<HttpEntity<?>> entityCaptor;

    private BackendApiService backendApiService;

    @BeforeEach
    void setUp() {
        backendApiService = new BackendApiService(restTemplate, objectMapper, BASE_URL);
    }

    @Test
    void shouldLoginUsingPostWithoutBearerHeader() {
        LoginRequest request = new LoginRequest();
        request.setUsername("francisco");
        request.setPassword("secreto");
        LoginResponse response = new LoginResponse();
        response.setToken("jwt-token");

        when(restTemplate.exchange(eq(BASE_URL + "/login"), eq(HttpMethod.POST), any(HttpEntity.class), eq(LoginResponse.class)))
                .thenReturn(ResponseEntity.ok(response));

        LoginResponse result = backendApiService.login(request);

        verify(restTemplate).exchange(eq(BASE_URL + "/login"), eq(HttpMethod.POST), entityCaptor.capture(), eq(LoginResponse.class));
        assertSame(response, result);
        assertSame(request, entityCaptor.getValue().getBody());
        assertEquals(MediaType.APPLICATION_JSON, entityCaptor.getValue().getHeaders().getContentType());
        assertEquals(null, entityCaptor.getValue().getHeaders().getFirst(HttpHeaders.AUTHORIZATION));
    }

    @Test
    void shouldHandlePatientAndAppointmentEndpointsWithBearerHeader() {
        PatientResponse patientResponse = patientResponse();
        AppointmentResponse appointmentResponse = appointmentResponse();
        PatientRequest patientRequest = new PatientRequest();
        AppointmentRequest appointmentRequest = new AppointmentRequest();

        when(restTemplate.exchange(eq(BASE_URL + "/patient"), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class)))
                .thenReturn(ResponseEntity.ok(List.of(patientResponse)));
        when(restTemplate.exchange(eq(BASE_URL + "/patient"), eq(HttpMethod.POST), any(HttpEntity.class), eq(PatientResponse.class)))
                .thenReturn(ResponseEntity.ok(patientResponse));
        when(restTemplate.exchange(eq(BASE_URL + "/appointment"), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class)))
                .thenReturn(ResponseEntity.ok(List.of(appointmentResponse)));
        when(restTemplate.exchange(eq(BASE_URL + "/appointment/9"), eq(HttpMethod.GET), any(HttpEntity.class), eq(AppointmentResponse.class)))
                .thenReturn(ResponseEntity.ok(appointmentResponse));
        when(restTemplate.exchange(eq(BASE_URL + "/appointment"), eq(HttpMethod.POST), any(HttpEntity.class), eq(AppointmentResponse.class)))
                .thenReturn(ResponseEntity.ok(appointmentResponse));

        List<PatientResponse> patients = backendApiService.getPatients("token-123");
        PatientResponse createdPatient = backendApiService.createPatient("token-123", patientRequest);
        List<AppointmentResponse> appointments = backendApiService.getAppointments("token-123");
        AppointmentResponse appointmentById = backendApiService.getAppointmentById("token-123", 9L);
        AppointmentResponse createdAppointment = backendApiService.createAppointment("token-123", appointmentRequest);

        verify(restTemplate).exchange(eq(BASE_URL + "/patient"), eq(HttpMethod.POST), entityCaptor.capture(), eq(PatientResponse.class));
        assertIterableEquals(List.of(patientResponse), patients);
        assertSame(patientResponse, createdPatient);
        assertIterableEquals(List.of(appointmentResponse), appointments);
        assertSame(appointmentResponse, appointmentById);
        assertSame(appointmentResponse, createdAppointment);
        assertEquals("Bearer token-123", entityCaptor.getValue().getHeaders().getFirst(HttpHeaders.AUTHORIZATION));
        assertSame(patientRequest, entityCaptor.getValue().getBody());
    }

    @Test
    void shouldHandleInvoiceEndpointsAndPdfDownload() {
        InvoiceResponse invoiceResponse = invoiceResponse();
        InvoiceFromAppointmentRequest invoiceRequest = new InvoiceFromAppointmentRequest();
        byte[] pdfBytes = "pdf".getBytes(StandardCharsets.UTF_8);
        HttpHeaders pdfHeaders = new HttpHeaders();
        pdfHeaders.setContentType(MediaType.APPLICATION_PDF);

        when(restTemplate.exchange(eq(BASE_URL + "/invoice"), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class)))
                .thenReturn(ResponseEntity.ok(null));
        when(restTemplate.exchange(eq(BASE_URL + "/invoice/appointment/11"), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class)))
                .thenReturn(ResponseEntity.ok(List.of(invoiceResponse)));
        when(restTemplate.exchange(eq(BASE_URL + "/invoice/15"), eq(HttpMethod.GET), any(HttpEntity.class), eq(InvoiceResponse.class)))
                .thenReturn(ResponseEntity.ok(invoiceResponse));
        when(restTemplate.exchange(eq(BASE_URL + "/invoice/appointment/11"), eq(HttpMethod.POST), any(HttpEntity.class), eq(InvoiceResponse.class)))
                .thenReturn(ResponseEntity.ok(invoiceResponse));
        when(restTemplate.exchange(eq(BASE_URL + "/invoice/pdf/15"), eq(HttpMethod.GET), any(HttpEntity.class), eq(byte[].class)))
                .thenReturn(new ResponseEntity<>(pdfBytes, pdfHeaders, HttpStatus.OK));

        List<InvoiceResponse> invoices = backendApiService.getInvoices("token-123");
        List<InvoiceResponse> invoicesByAppointment = backendApiService.getInvoicesByAppointment("token-123", 11L);
        InvoiceResponse invoiceById = backendApiService.getInvoiceById("token-123", 15L);
        InvoiceResponse createdInvoice = backendApiService.createInvoice("token-123", 11L, invoiceRequest);
        ResponseEntity<byte[]> pdfResponse = backendApiService.downloadInvoicePdf("token-123", 15L);

        verify(restTemplate).exchange(eq(BASE_URL + "/invoice/pdf/15"), eq(HttpMethod.GET), entityCaptor.capture(), eq(byte[].class));
        assertIterableEquals(List.of(), invoices);
        assertIterableEquals(List.of(invoiceResponse), invoicesByAppointment);
        assertSame(invoiceResponse, invoiceById);
        assertSame(invoiceResponse, createdInvoice);
        assertArrayEquals(pdfBytes, pdfResponse.getBody());
        assertEquals(MediaType.APPLICATION_PDF, pdfResponse.getHeaders().getContentType());
        assertEquals("Bearer token-123", entityCaptor.getValue().getHeaders().getFirst(HttpHeaders.AUTHORIZATION));
        assertTrueAcceptsPdf(entityCaptor.getValue().getHeaders().getAccept());
    }

    @Test
    void shouldHandleCareMedicationAndAdoptionEndpoints() {
        CareResponse careResponse = careResponse();
        MedicationResponse medicationResponse = medicationResponse();
        AdoptionPetResponse petResponse = adoptionPetResponse();
        AdoptionResponse adoptionResponse = adoptionResponse();
        AdoptionPetRequest petRequest = new AdoptionPetRequest();
        AdoptionRequest adoptionRequest = new AdoptionRequest();

        String catalogUrl = BASE_URL + "/adoption/pets?species=dog&location=Santiago&gender=male&age=young";

        when(restTemplate.exchange(eq(BASE_URL + "/care"), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class)))
                .thenReturn(ResponseEntity.ok(List.of(careResponse)));
        when(restTemplate.exchange(eq(BASE_URL + "/medication"), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class)))
                .thenReturn(ResponseEntity.ok(List.of(medicationResponse)));
        when(restTemplate.exchange(eq(catalogUrl), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class)))
                .thenReturn(ResponseEntity.ok(List.of(petResponse)));
        when(restTemplate.exchange(eq(BASE_URL + "/adoption/pets/manage"), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class)))
                .thenReturn(ResponseEntity.ok(List.of(petResponse)));
        when(restTemplate.exchange(eq(BASE_URL + "/adoption/pets/manage/21"), eq(HttpMethod.GET), any(HttpEntity.class), eq(AdoptionPetResponse.class)))
                .thenReturn(ResponseEntity.ok(petResponse));
        when(restTemplate.exchange(eq(BASE_URL + "/adoption/pets"), eq(HttpMethod.POST), any(HttpEntity.class), eq(AdoptionPetResponse.class)))
                .thenReturn(ResponseEntity.ok(petResponse));
        when(restTemplate.exchange(eq(BASE_URL + "/adoption/pets/21"), eq(HttpMethod.PUT), any(HttpEntity.class), eq(AdoptionPetResponse.class)))
                .thenReturn(ResponseEntity.ok(petResponse));
        when(restTemplate.exchange(eq(BASE_URL + "/adoption/pets/21"), eq(HttpMethod.DELETE), any(HttpEntity.class), eq(Void.class)))
                .thenReturn(ResponseEntity.ok().build());
        when(restTemplate.exchange(eq(BASE_URL + "/adoption/pets/21/adoptions"), eq(HttpMethod.POST), any(HttpEntity.class), eq(AdoptionResponse.class)))
                .thenReturn(ResponseEntity.ok(adoptionResponse));
        when(restTemplate.exchange(eq(BASE_URL + "/adoption/records"), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class)))
                .thenReturn(ResponseEntity.ok(List.of(adoptionResponse)));
        when(restTemplate.exchange(eq(BASE_URL + "/adoption/records/30"), eq(HttpMethod.GET), any(HttpEntity.class), eq(AdoptionResponse.class)))
                .thenReturn(ResponseEntity.ok(adoptionResponse));

        List<CareResponse> cares = backendApiService.getCares("token-123");
        List<MedicationResponse> medications = backendApiService.getMedications("token-123");
        List<AdoptionPetResponse> catalog = backendApiService.getCatalog(" dog ", " Santiago ", " male ", " young ");
        List<AdoptionPetResponse> managedPets = backendApiService.getManagedPets("token-123");
        AdoptionPetResponse managedPet = backendApiService.getManagedPet("token-123", 21L);
        AdoptionPetResponse createdPet = backendApiService.createPet("token-123", petRequest);
        AdoptionPetResponse updatedPet = backendApiService.updatePet("token-123", 21L, petRequest);
        assertDoesNotThrow(() -> backendApiService.deletePet("token-123", 21L));
        AdoptionResponse adoption = backendApiService.registerAdoption("token-123", 21L, adoptionRequest);
        List<AdoptionResponse> records = backendApiService.getAdoptionRecords("token-123");
        AdoptionResponse record = backendApiService.getAdoptionRecord("token-123", 30L);

        assertIterableEquals(List.of(careResponse), cares);
        assertIterableEquals(List.of(medicationResponse), medications);
        assertIterableEquals(List.of(petResponse), catalog);
        assertIterableEquals(List.of(petResponse), managedPets);
        assertSame(petResponse, managedPet);
        assertSame(petResponse, createdPet);
        assertSame(petResponse, updatedPet);
        assertSame(adoptionResponse, adoption);
        assertIterableEquals(List.of(adoptionResponse), records);
        assertSame(adoptionResponse, record);
    }

    @Test
    void shouldTranslateJsonErrorMessageIntoBackendServiceException() throws Exception {
        HttpClientErrorException exception = HttpClientErrorException.create(
                HttpStatus.UNAUTHORIZED,
                "Unauthorized",
                HttpHeaders.EMPTY,
                "{\"message\":\"Token vencido\"}".getBytes(StandardCharsets.UTF_8),
                StandardCharsets.UTF_8
        );
        ApiErrorResponse apiErrorResponse = new ApiErrorResponse();
        apiErrorResponse.setMessage("Token vencido");

        when(restTemplate.exchange(eq(BASE_URL + "/patient"), eq(HttpMethod.GET), any(HttpEntity.class), any(ParameterizedTypeReference.class)))
                .thenThrow(exception);
        when(objectMapper.readValue("{\"message\":\"Token vencido\"}", ApiErrorResponse.class)).thenReturn(apiErrorResponse);

        BackendServiceException thrown = assertThrows(BackendServiceException.class,
                () -> backendApiService.getPatients("token-123"));

        assertEquals(HttpStatus.UNAUTHORIZED, thrown.getStatusCode());
        assertEquals("Token vencido", thrown.getMessage());
    }

    @Test
    void shouldUseRawBodyWhenHttpErrorIsNotJson() throws Exception {
        HttpClientErrorException exception = HttpClientErrorException.create(
                HttpStatus.BAD_REQUEST,
                "Bad Request",
                HttpHeaders.EMPTY,
                "Error plano".getBytes(StandardCharsets.UTF_8),
                StandardCharsets.UTF_8
        );

        when(restTemplate.exchange(eq(BASE_URL + "/invoice/15"), eq(HttpMethod.GET), any(HttpEntity.class), eq(InvoiceResponse.class)))
                .thenThrow(exception);
        when(objectMapper.readValue("Error plano", ApiErrorResponse.class)).thenThrow(new RuntimeException("no json"));

        BackendServiceException thrown = assertThrows(BackendServiceException.class,
                () -> backendApiService.getInvoiceById("token-123", 15L));

        assertEquals(HttpStatus.BAD_REQUEST, thrown.getStatusCode());
        assertEquals("Error plano", thrown.getMessage());
    }

    @Test
    void shouldUseGenericMessageWhenHttpErrorBodyIsEmpty() {
        HttpClientErrorException exception = HttpClientErrorException.create(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Server Error",
                HttpHeaders.EMPTY,
                new byte[0],
                StandardCharsets.UTF_8
        );

        when(restTemplate.exchange(eq(BASE_URL + "/adoption/pets/21"), eq(HttpMethod.DELETE), any(HttpEntity.class), eq(Void.class)))
                .thenThrow(exception);

        BackendServiceException thrown = assertThrows(BackendServiceException.class,
                () -> backendApiService.deletePet("token-123", 21L));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, thrown.getStatusCode());
        assertEquals("No fue posible completar la solicitud. Intente nuevamente.", thrown.getMessage());
    }

    @Test
    void shouldWrapConnectionErrorsAsServiceUnavailable() {
        when(restTemplate.exchange(eq(BASE_URL + "/patient"), eq(HttpMethod.POST), any(HttpEntity.class), eq(PatientResponse.class)))
                .thenThrow(new RestClientException("conexion fallida"));

        BackendServiceException thrown = assertThrows(BackendServiceException.class,
                () -> backendApiService.createPatient("token-123", new PatientRequest()));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, thrown.getStatusCode());
        assertEquals("No fue posible conectar con el servicio del sistema. Intente nuevamente.", thrown.getMessage());
    }

    private PatientResponse patientResponse() {
        PatientResponse patientResponse = new PatientResponse();
        patientResponse.setId(1L);
        patientResponse.setName("Toby");
        patientResponse.setSpecies("Dog");
        patientResponse.setBreed("Beagle");
        patientResponse.setAge(5);
        patientResponse.setOwner("Maria");
        return patientResponse;
    }

    private AppointmentResponse appointmentResponse() {
        AppointmentResponse appointmentResponse = new AppointmentResponse();
        appointmentResponse.setId(9L);
        appointmentResponse.setPatientId(1L);
        appointmentResponse.setPatientName("Toby");
        appointmentResponse.setOwner("Maria");
        appointmentResponse.setDate(LocalDate.of(2026, 5, 5));
        appointmentResponse.setTime(LocalTime.of(10, 0));
        appointmentResponse.setReason("Control");
        appointmentResponse.setVeterinarian("Dr. Soto");
        return appointmentResponse;
    }

    private InvoiceResponse invoiceResponse() {
        InvoiceResponse invoiceResponse = new InvoiceResponse();
        invoiceResponse.setId(15L);
        invoiceResponse.setAppointmentId(11L);
        invoiceResponse.setPatientId(1L);
        invoiceResponse.setPatientName("Toby");
        invoiceResponse.setOwner("Maria");
        invoiceResponse.setVeterinarian("Dr. Soto");
        invoiceResponse.setDate(LocalDate.of(2026, 5, 5));
        invoiceResponse.setTime(LocalTime.of(11, 0));
        invoiceResponse.setTotalCost(25000.0);
        return invoiceResponse;
    }

    private CareResponse careResponse() {
        CareResponse careResponse = new CareResponse();
        careResponse.setId(1L);
        careResponse.setName("Vacuna");
        careResponse.setCost(15000.0);
        return careResponse;
    }

    private MedicationResponse medicationResponse() {
        MedicationResponse medicationResponse = new MedicationResponse();
        medicationResponse.setId(1L);
        medicationResponse.setName("Antibiotico");
        medicationResponse.setCost(5000.0);
        return medicationResponse;
    }

    private AdoptionPetResponse adoptionPetResponse() {
        AdoptionPetResponse adoptionPetResponse = new AdoptionPetResponse();
        adoptionPetResponse.setId(21L);
        adoptionPetResponse.setName("Luna");
        adoptionPetResponse.setSpecies("Dog");
        adoptionPetResponse.setBreed("Mestizo");
        adoptionPetResponse.setAge(4);
        adoptionPetResponse.setGender("Female");
        adoptionPetResponse.setLocation("Santiago");
        adoptionPetResponse.setStatus("AVAILABLE");
        return adoptionPetResponse;
    }

    private AdoptionResponse adoptionResponse() {
        AdoptionResponse adoptionResponse = new AdoptionResponse();
        adoptionResponse.setId(30L);
        adoptionResponse.setPetId(21L);
        adoptionResponse.setPetName("Luna");
        adoptionResponse.setAdopterName("Ana");
        return adoptionResponse;
    }

    private void assertTrueAcceptsPdf(List<MediaType> acceptedTypes) {
        assertEquals(List.of(MediaType.APPLICATION_PDF, MediaType.APPLICATION_OCTET_STREAM, MediaType.ALL), acceptedTypes);
    }
}

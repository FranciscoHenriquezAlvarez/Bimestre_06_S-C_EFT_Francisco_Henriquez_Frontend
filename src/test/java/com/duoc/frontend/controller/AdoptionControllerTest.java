package com.duoc.frontend.controller;

import com.duoc.frontend.dto.request.AdoptionPetRequest;
import com.duoc.frontend.dto.request.AdoptionRequest;
import com.duoc.frontend.dto.response.AdoptionPetResponse;
import com.duoc.frontend.dto.response.AdoptionResponse;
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
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdoptionControllerTest {

    @Mock
    private BackendApiService backendApiService;

    @Mock
    private JwtCookieService jwtCookieService;

    @Test
    void shouldRenderCatalogAndKeepFilters() {
        AdoptionController controller = new AdoptionController(backendApiService, jwtCookieService);
        ExtendedModelMap model = new ExtendedModelMap();

        when(backendApiService.getCatalog("dog", "Santiago", "male", "young"))
                .thenReturn(List.of(new AdoptionPetResponse()));

        String view = controller.catalog("dog", "Santiago", "male", "young", model);

        assertEquals("adoption/catalog", view);
        assertEquals(1, ((List<?>) model.get("pets")).size());
        assertEquals("dog", model.get("species"));
        assertEquals("Santiago", model.get("location"));
        assertEquals("male", model.get("gender"));
        assertEquals("young", model.get("age"));
    }

    @Test
    void shouldRenderCatalogWithErrorWhenBackendFails() {
        AdoptionController controller = new AdoptionController(backendApiService, jwtCookieService);
        ExtendedModelMap model = new ExtendedModelMap();

        when(backendApiService.getCatalog(null, null, null, null))
                .thenThrow(new BackendServiceException(HttpStatus.BAD_REQUEST, "No disponible"));

        String view = controller.catalog(null, null, null, null, model);

        assertEquals("adoption/catalog", view);
        assertEquals(List.of(), model.get("pets"));
        assertEquals("No disponible", model.get("errorMessage"));
    }

    @Test
    void shouldRenderManagedPetsAndHandleErrors() {
        AdoptionController controller = new AdoptionController(backendApiService, jwtCookieService);
        MockHttpServletRequest request = new MockHttpServletRequest();
        ExtendedModelMap model = new ExtendedModelMap();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");
        when(backendApiService.getManagedPets("token-123"))
                .thenReturn(List.of(new AdoptionPetResponse()))
                .thenThrow(new BackendServiceException(HttpStatus.UNAUTHORIZED, "Token vencido"))
                .thenThrow(new BackendServiceException(HttpStatus.BAD_REQUEST, "No disponible"));

        assertEquals("adoption/manage", controller.managePets(request, model));
        assertEquals(1, ((List<?>) model.get("pets")).size());
        assertEquals("redirect:/login", controller.managePets(request, new ExtendedModelMap()));

        ExtendedModelMap errorModel = new ExtendedModelMap();
        String errorView = controller.managePets(request, errorModel);
        assertEquals("adoption/manage", errorView);
        assertEquals(List.of(), errorModel.get("pets"));
        assertEquals("No disponible", errorModel.get("errorMessage"));
    }

    @Test
    void shouldRenderNewPetForm() {
        AdoptionController controller = new AdoptionController(backendApiService, jwtCookieService);
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.newPetForm(model);

        assertEquals("adoption/pet-form", view);
        assertNotNull(model.get("petRequest"));
        assertEquals("Registrar mascota en adopcion", model.get("formTitle"));
        assertEquals("/adoption/manage", model.get("formAction"));
    }

    @Test
    void shouldRenderEditPetFormWithTranslatedValues() {
        AdoptionController controller = new AdoptionController(backendApiService, jwtCookieService);
        MockHttpServletRequest request = new MockHttpServletRequest();
        ExtendedModelMap model = new ExtendedModelMap();
        AdoptionPetResponse petResponse = new AdoptionPetResponse();
        petResponse.setName("Luna");
        petResponse.setSpecies("perro");
        petResponse.setBreed("Mestizo");
        petResponse.setAge(4);
        petResponse.setGender("hembra");
        petResponse.setLocation("Santiago");
        petResponse.setStatus("no_disponible");
        petResponse.setPhotoUrl("https://img/pet.png");

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");
        when(backendApiService.getManagedPet("token-123", 21L)).thenReturn(petResponse);

        String view = controller.editPetForm(21L, request, model);

        AdoptionPetRequest petRequest = (AdoptionPetRequest) model.get("petRequest");
        assertEquals("adoption/pet-form", view);
        assertEquals("Dog", petRequest.getSpecies());
        assertEquals("Female", petRequest.getGender());
        assertEquals("UNAVAILABLE", petRequest.getStatus());
        assertEquals("Editar mascota en adopcion", model.get("formTitle"));
        assertEquals("/adoption/manage/21", model.get("formAction"));
    }

    @Test
    void shouldHandleUnauthorizedAndBusinessErrorWhenEditingPet() {
        AdoptionController controller = new AdoptionController(backendApiService, jwtCookieService);
        MockHttpServletRequest request = new MockHttpServletRequest();
        ExtendedModelMap model = new ExtendedModelMap();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");
        when(backendApiService.getManagedPet("token-123", 21L))
                .thenThrow(new BackendServiceException(HttpStatus.UNAUTHORIZED, "Token vencido"))
                .thenThrow(new BackendServiceException(HttpStatus.BAD_REQUEST, "No disponible"));

        assertEquals("redirect:/login", controller.editPetForm(21L, request, new ExtendedModelMap()));

        String view = controller.editPetForm(21L, request, model);
        assertEquals("redirect:/adoption/manage", view);
        assertEquals("No disponible", model.get("errorMessage"));
    }

    @Test
    void shouldCreatePetAndHandleFailures() {
        AdoptionController controller = new AdoptionController(backendApiService, jwtCookieService);
        AdoptionPetRequest petRequest = new AdoptionPetRequest();
        MockHttpServletRequest request = new MockHttpServletRequest();
        RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");

        String successView = controller.createPet(petRequest, request, redirectAttributes);
        assertEquals("redirect:/adoption/manage", successView);
        assertEquals("Mascota en adopcion registrada correctamente", redirectAttributes.getFlashAttributes().get("successMessage"));

        when(backendApiService.createPet("token-123", petRequest))
                .thenThrow(new BackendServiceException(HttpStatus.UNAUTHORIZED, "Token vencido"))
                .thenThrow(new BackendServiceException(HttpStatus.BAD_REQUEST, "Datos invalidos"));

        assertEquals("redirect:/login", controller.createPet(petRequest, request, new RedirectAttributesModelMap()));

        RedirectAttributesModelMap errorAttributes = new RedirectAttributesModelMap();
        String errorView = controller.createPet(petRequest, request, errorAttributes);
        assertEquals("redirect:/adoption/manage/new", errorView);
        assertEquals("Datos invalidos", errorAttributes.getFlashAttributes().get("errorMessage"));
        assertEquals(petRequest, errorAttributes.getFlashAttributes().get("petRequest"));
    }

    @Test
    void shouldUpdatePetAndHandleFailures() {
        AdoptionController controller = new AdoptionController(backendApiService, jwtCookieService);
        AdoptionPetRequest petRequest = new AdoptionPetRequest();
        MockHttpServletRequest request = new MockHttpServletRequest();
        RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");

        String successView = controller.updatePet(21L, petRequest, request, redirectAttributes);
        assertEquals("redirect:/adoption/manage", successView);
        assertEquals("Mascota en adopcion actualizada correctamente", redirectAttributes.getFlashAttributes().get("successMessage"));

        when(backendApiService.updatePet("token-123", 21L, petRequest))
                .thenThrow(new BackendServiceException(HttpStatus.UNAUTHORIZED, "Token vencido"))
                .thenThrow(new BackendServiceException(HttpStatus.BAD_REQUEST, "Datos invalidos"));

        assertEquals("redirect:/login", controller.updatePet(21L, petRequest, request, new RedirectAttributesModelMap()));

        RedirectAttributesModelMap errorAttributes = new RedirectAttributesModelMap();
        String errorView = controller.updatePet(21L, petRequest, request, errorAttributes);
        assertEquals("redirect:/adoption/manage/21", errorView);
        assertEquals("Datos invalidos", errorAttributes.getFlashAttributes().get("errorMessage"));
        assertEquals(petRequest, errorAttributes.getFlashAttributes().get("petRequest"));
    }

    @Test
    void shouldDeletePetAndHandleFailures() {
        AdoptionController controller = new AdoptionController(backendApiService, jwtCookieService);
        MockHttpServletRequest request = new MockHttpServletRequest();
        RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");

        String successView = controller.deletePet(21L, request, redirectAttributes);
        assertEquals("redirect:/adoption/manage", successView);
        assertEquals("Mascota en adopcion eliminada correctamente", redirectAttributes.getFlashAttributes().get("successMessage"));

        doThrow(new BackendServiceException(HttpStatus.UNAUTHORIZED, "Token vencido"))
                .doThrow(new BackendServiceException(HttpStatus.BAD_REQUEST, "No disponible"))
                .when(backendApiService).deletePet("token-123", 21L);

        assertEquals("redirect:/login", controller.deletePet(21L, request, new RedirectAttributesModelMap()));

        RedirectAttributesModelMap errorAttributes = new RedirectAttributesModelMap();
        String errorView = controller.deletePet(21L, request, errorAttributes);
        assertEquals("redirect:/adoption/manage", errorView);
        assertEquals("No disponible", errorAttributes.getFlashAttributes().get("errorMessage"));
    }

    @Test
    void shouldRenderAdoptionFormAndHandleErrors() {
        AdoptionController controller = new AdoptionController(backendApiService, jwtCookieService);
        MockHttpServletRequest request = new MockHttpServletRequest();
        ExtendedModelMap model = new ExtendedModelMap();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");
        when(backendApiService.getManagedPet("token-123", 21L))
                .thenReturn(new AdoptionPetResponse())
                .thenThrow(new BackendServiceException(HttpStatus.UNAUTHORIZED, "Token vencido"))
                .thenThrow(new BackendServiceException(HttpStatus.BAD_REQUEST, "No disponible"));

        String successView = controller.adoptionForm(21L, request, model);
        assertEquals("adoption/adoption-form", successView);
        assertNotNull(model.get("pet"));
        assertNotNull(model.get("adoptionRequest"));

        assertEquals("redirect:/login", controller.adoptionForm(21L, request, new ExtendedModelMap()));

        ExtendedModelMap errorModel = new ExtendedModelMap();
        String errorView = controller.adoptionForm(21L, request, errorModel);
        assertEquals("adoption/adoption-form", errorView);
        assertEquals("No disponible", errorModel.get("errorMessage"));
        assertNotNull(errorModel.get("adoptionRequest"));
    }

    @Test
    void shouldRegisterAdoptionAndHandleFailures() {
        AdoptionController controller = new AdoptionController(backendApiService, jwtCookieService);
        AdoptionRequest adoptionRequest = new AdoptionRequest();
        MockHttpServletRequest request = new MockHttpServletRequest();
        RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");

        String successView = controller.registerAdoption(21L, adoptionRequest, request, redirectAttributes);
        assertEquals("redirect:/adoption/records", successView);
        assertEquals("Adopcion registrada correctamente", redirectAttributes.getFlashAttributes().get("successMessage"));

        when(backendApiService.registerAdoption("token-123", 21L, adoptionRequest))
                .thenThrow(new BackendServiceException(HttpStatus.UNAUTHORIZED, "Token vencido"))
                .thenThrow(new BackendServiceException(HttpStatus.BAD_REQUEST, "Datos invalidos"));

        assertEquals("redirect:/login", controller.registerAdoption(21L, adoptionRequest, request, new RedirectAttributesModelMap()));

        RedirectAttributesModelMap errorAttributes = new RedirectAttributesModelMap();
        String errorView = controller.registerAdoption(21L, adoptionRequest, request, errorAttributes);
        assertEquals("redirect:/adoption/adopt/21", errorView);
        assertEquals("Datos invalidos", errorAttributes.getFlashAttributes().get("errorMessage"));
        assertEquals(adoptionRequest, errorAttributes.getFlashAttributes().get("adoptionRequest"));
    }

    @Test
    void shouldRenderAdoptionRecordsAndHandleErrors() {
        AdoptionController controller = new AdoptionController(backendApiService, jwtCookieService);
        MockHttpServletRequest request = new MockHttpServletRequest();
        ExtendedModelMap model = new ExtendedModelMap();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");
        when(backendApiService.getAdoptionRecords("token-123"))
                .thenReturn(List.of(new AdoptionResponse()))
                .thenThrow(new BackendServiceException(HttpStatus.UNAUTHORIZED, "Token vencido"))
                .thenThrow(new BackendServiceException(HttpStatus.BAD_REQUEST, "No disponible"));

        String successView = controller.adoptionRecords(request, model);
        assertEquals("adoption/records", successView);
        assertEquals(1, ((List<?>) model.get("records")).size());
        assertEquals("redirect:/login", controller.adoptionRecords(request, new ExtendedModelMap()));

        ExtendedModelMap errorModel = new ExtendedModelMap();
        String errorView = controller.adoptionRecords(request, errorModel);
        assertEquals("adoption/records", errorView);
        assertEquals(List.of(), errorModel.get("records"));
        assertEquals("No disponible", errorModel.get("errorMessage"));
    }

    @Test
    void shouldRenderAdoptionRecordDetailAndHandleErrors() {
        AdoptionController controller = new AdoptionController(backendApiService, jwtCookieService);
        MockHttpServletRequest request = new MockHttpServletRequest();
        ExtendedModelMap model = new ExtendedModelMap();

        when(jwtCookieService.extractToken(request)).thenReturn("token-123");
        when(backendApiService.getAdoptionRecord("token-123", 30L))
                .thenReturn(new AdoptionResponse())
                .thenThrow(new BackendServiceException(HttpStatus.UNAUTHORIZED, "Token vencido"))
                .thenThrow(new BackendServiceException(HttpStatus.BAD_REQUEST, "No disponible"));

        String successView = controller.adoptionRecordDetail(30L, request, model);
        assertEquals("adoption/record-detail", successView);
        assertNotNull(model.get("record"));
        assertEquals("redirect:/login", controller.adoptionRecordDetail(30L, request, new ExtendedModelMap()));

        ExtendedModelMap errorModel = new ExtendedModelMap();
        String errorView = controller.adoptionRecordDetail(30L, request, errorModel);
        assertEquals("adoption/record-detail", errorView);
        assertEquals("No disponible", errorModel.get("errorMessage"));
    }
}

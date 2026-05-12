package com.duoc.frontend.dto.request;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RequestDtoTest {

    @Test
    void shouldStoreMainFormValuesInRequestDtos() {
        AppointmentRequest appointmentRequest = new AppointmentRequest();
        appointmentRequest.setPatientId(10L);
        appointmentRequest.setDate("2026-05-05");
        appointmentRequest.setTime("10:15");
        appointmentRequest.setReason("Control");
        appointmentRequest.setVeterinarian("Dr. Soto");

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("francisco");
        loginRequest.setPassword("secreto");

        PatientRequest patientRequest = new PatientRequest();
        patientRequest.setName("Toby");
        patientRequest.setSpecies("Dog");
        patientRequest.setBreed("Beagle");
        patientRequest.setAge(7);
        patientRequest.setOwner("Maria");

        assertEquals(10L, appointmentRequest.getPatientId());
        assertEquals("2026-05-05", appointmentRequest.getDate());
        assertEquals("10:15", appointmentRequest.getTime());
        assertEquals("Control", appointmentRequest.getReason());
        assertEquals("Dr. Soto", appointmentRequest.getVeterinarian());

        assertEquals("francisco", loginRequest.getUsername());
        assertEquals("secreto", loginRequest.getPassword());

        assertEquals("Toby", patientRequest.getName());
        assertEquals("Dog", patientRequest.getSpecies());
        assertEquals("Beagle", patientRequest.getBreed());
        assertEquals(7, patientRequest.getAge());
        assertEquals("Maria", patientRequest.getOwner());
    }

    @Test
    void shouldExposeDefaultAndUpdatedListsInInvoiceRequest() {
        InvoiceFromAppointmentRequest invoiceRequest = new InvoiceFromAppointmentRequest();

        assertNotNull(invoiceRequest.getCareIds());
        assertNotNull(invoiceRequest.getMedicationIds());
        assertTrue(invoiceRequest.getCareIds().isEmpty());
        assertTrue(invoiceRequest.getMedicationIds().isEmpty());

        invoiceRequest.setCareIds(List.of(1L, 2L));
        invoiceRequest.setMedicationIds(List.of(3L, 4L));

        assertEquals(List.of(1L, 2L), invoiceRequest.getCareIds());
        assertEquals(List.of(3L, 4L), invoiceRequest.getMedicationIds());
    }
}
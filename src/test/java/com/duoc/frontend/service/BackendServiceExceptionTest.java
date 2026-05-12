package com.duoc.frontend.service;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BackendServiceExceptionTest {

    @Test
    void shouldIdentifyUnauthorizedStatus() {
        BackendServiceException exception = new BackendServiceException(HttpStatus.UNAUTHORIZED, "No autorizado");

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        assertTrue(exception.isUnauthorized());
    }

    @Test
    void shouldRejectNonUnauthorizedStatus() {
        BackendServiceException exception = new BackendServiceException(HttpStatus.BAD_REQUEST, "Solicitud invalida");

        assertFalse(exception.isUnauthorized());
    }
}

package com.duoc.frontend.dto.response;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ResponseDtoTest {

    @Test
    void shouldStoreBasicValuesInResponseDtos() {
        ApiErrorResponse apiErrorResponse = new ApiErrorResponse();
        apiErrorResponse.setStatus(400);
        apiErrorResponse.setError("Bad Request");
        apiErrorResponse.setMessage("Error de validacion");

        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setToken("jwt-token");
        loginResponse.setType("Bearer");
        loginResponse.setUsername("francisco");

        assertEquals(400, apiErrorResponse.getStatus());
        assertEquals("Bad Request", apiErrorResponse.getError());
        assertEquals("Error de validacion", apiErrorResponse.getMessage());

        assertEquals("jwt-token", loginResponse.getToken());
        assertEquals("Bearer", loginResponse.getType());
        assertEquals("francisco", loginResponse.getUsername());
    }
}
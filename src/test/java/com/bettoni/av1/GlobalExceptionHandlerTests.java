package com.bettoni.av1;

import com.bettoni.av1.controller.GlobalExceptionHandler;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerTests {
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void mapsEntityNotFoundToNotFoundResponse() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/abrigo/1");

        var response = handler.notFound(new EntityNotFoundException("Abrigo não encontrado"), request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Abrigo não encontrado", response.getBody().message());
        assertNotNull(response.getBody().timestamp());
    }

    @Test
    void mapsUnexpectedExceptionToGenericServerErrorResponse() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/teste");

        var response = handler.internalServerError(new IllegalStateException("detalhe interno"), request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Erro interno do servidor.", response.getBody().message());
        assertNotNull(response.getBody().timestamp());
    }
}

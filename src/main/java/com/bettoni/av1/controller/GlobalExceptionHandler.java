package com.bettoni.av1.controller;

import com.bettoni.av1.dtos.ErrorResponse;
import com.bettoni.av1.exception.AuthorizationException;
import com.bettoni.av1.exception.ResourceNotFoundException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ConstraintViolation;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> validation(
            MethodArgumentNotValidException exception,
            HttpServletRequest request) {
        Map<String, List<String>> details = new LinkedHashMap<>();
        for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
            details.computeIfAbsent(fieldError.getField(), ignored -> new ArrayList<>())
                    .add(fieldError.getDefaultMessage());
        }
        return response(HttpStatus.BAD_REQUEST, "Dados inválidos.", request, details);
    }

    @ExceptionHandler({
            ConstraintViolationException.class,
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<ErrorResponse> badRequest(Exception exception, HttpServletRequest request) {
        Map<String, List<String>> details = new LinkedHashMap<>();
        if (exception instanceof ConstraintViolationException violationException) {
            for (ConstraintViolation<?> violation : violationException.getConstraintViolations()) {
                details.computeIfAbsent(violation.getPropertyPath().toString(), ignored -> new ArrayList<>())
                        .add(violation.getMessage());
            }
        } else if (exception instanceof MethodArgumentTypeMismatchException mismatchException) {
            details.put(mismatchException.getName(), List.of("Formato inválido."));
        } else if (exception instanceof HttpMessageNotReadableException) {
            details.put("body", List.of("O corpo da requisição está ausente ou em formato inválido."));
        }
        return response(HttpStatus.BAD_REQUEST, "Requisição inválida.", request, details);
    }

    @ExceptionHandler({ResourceNotFoundException.class, EntityNotFoundException.class})
    public ResponseEntity<ErrorResponse> notFound(
            RuntimeException exception,
            HttpServletRequest request) {
        return response(HttpStatus.NOT_FOUND, exception.getMessage(), request, Map.of());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> routeNotFound(HttpServletRequest request) {
        return response(HttpStatus.NOT_FOUND, "Endpoint não encontrado.", request, Map.of());
    }

    @ExceptionHandler(AuthorizationException.class)
    public ResponseEntity<ErrorResponse> forbidden(
            AuthorizationException exception,
            HttpServletRequest request) {
        return response(HttpStatus.FORBIDDEN, exception.getMessage(), request, Map.of());
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> unauthorized(HttpServletRequest request) {
        return response(HttpStatus.UNAUTHORIZED, "Credenciais inválidas ou ausentes.", request, Map.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> conflict(
            DataIntegrityViolationException exception,
            HttpServletRequest request) {
        return response(HttpStatus.CONFLICT, conflictMessage(exception), request, Map.of());
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> businessRule(
            ResponseStatusException exception,
            HttpServletRequest request) {
        HttpStatus status = HttpStatus.resolve(exception.getStatusCode().value());
        HttpStatus resolvedStatus = status == null ? HttpStatus.INTERNAL_SERVER_ERROR : status;
        String message = exception.getReason() == null ? resolvedStatus.getReasonPhrase() : exception.getReason();
        return response(resolvedStatus, message, request, Map.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> internalServerError(
            Exception exception,
            HttpServletRequest request) {
        logger.error("Erro inesperado ao processar a requisição.", exception);
        return response(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno do servidor.", request, Map.of());
    }

    private ResponseEntity<ErrorResponse> response(
            HttpStatus status,
            String message,
            HttpServletRequest request,
            Map<String, List<String>> details) {
        return ResponseEntity.status(status).body(new ErrorResponse(
                LocalDateTime.now(), status.value(), message, request.getRequestURI(), details));
    }

    private String conflictMessage(DataIntegrityViolationException exception) {
        StringBuilder causeMessages = new StringBuilder();
        Throwable current = exception;
        while (current != null) {
            if (current.getMessage() != null) {
                causeMessages.append(current.getMessage()).append(' ');
            }
            if (current.getCause() == current) {
                break;
            }
            current = current.getCause();
        }
        String normalized = causeMessages.toString().toLowerCase(Locale.ROOT);
        if (normalized.contains("email")) {
            return "Já existe um usuário cadastrado com este e-mail.";
        }
        if (normalized.contains("identificado")) {
            return "Já existe um sensor cadastrado com este identificador.";
        }
        if (normalized.contains("endereco_id")) {
            return "Já existe um recurso cadastrado para este endereço.";
        }
        if (normalized.contains("sensor_id")) {
            return "Já existe um ponto monitorado cadastrado com este sensor.";
        }
        return "Conflito de dados: verifique valores duplicados ou vínculos existentes.";
    }
}

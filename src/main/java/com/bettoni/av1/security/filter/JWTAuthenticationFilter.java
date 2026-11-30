package com.bettoni.av1.security.filter;

import com.bettoni.av1.dtos.ErrorResponse;
import com.bettoni.av1.dtos.LoginRequest;
import com.bettoni.av1.dtos.LoginResponse;
import com.bettoni.av1.security.UsuarioPrincipal;
import com.bettoni.av1.security.util.JWTUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class JWTAuthenticationFilter extends OncePerRequestFilter {
    private final AuthenticationManager authenticationManager;
    private final JWTUtil jwtUtil;
    private final ObjectMapper objectMapper;
    private final Validator validator;

    public JWTAuthenticationFilter(
            AuthenticationManager authenticationManager,
            JWTUtil jwtUtil,
            ObjectMapper objectMapper,
            Validator validator) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.objectMapper = objectMapper;
        this.validator = validator;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !HttpMethod.POST.matches(request.getMethod()) || !"/login".equals(request.getServletPath());
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        LoginRequest loginRequest;
        try {
            loginRequest = objectMapper.readValue(request.getInputStream(), LoginRequest.class);
        } catch (IOException exception) {
            writeError(response, request, HttpStatus.BAD_REQUEST,
                    "Dados inválidos.", Map.of("body", List.of("O corpo da requisição está ausente ou em formato inválido.")));
            return;
        }

        if (loginRequest == null) {
            writeError(response, request, HttpStatus.BAD_REQUEST,
                    "Dados inválidos.", Map.of("body", List.of("Informe e-mail e senha.")));
            return;
        }

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(loginRequest);
        if (!violations.isEmpty()) {
            Map<String, List<String>> details = new LinkedHashMap<>();
            for (ConstraintViolation<LoginRequest> violation : violations) {
                details.computeIfAbsent(violation.getPropertyPath().toString(), ignored -> new ArrayList<>())
                        .add(violation.getMessage());
            }
            writeError(response, request, HttpStatus.BAD_REQUEST, "Dados inválidos.", details);
            return;
        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.email(), loginRequest.senha()));
            UsuarioPrincipal principal = (UsuarioPrincipal) authentication.getPrincipal();
            String token = jwtUtil.generateToken(principal);
            response.setStatus(HttpStatus.OK.value());
            response.setHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            objectMapper.writeValue(response.getOutputStream(), new LoginResponse(
                    principal.getId(), principal.getNome(), principal.getUsername(), principal.getPerfil()));
        } catch (AuthenticationException exception) {
            writeError(response, request, HttpStatus.UNAUTHORIZED,
                    "Credenciais inválidas.", Map.of());
        }
    }

    private void writeError(
            HttpServletResponse response,
            HttpServletRequest request,
            HttpStatus status,
            String message,
            Map<String, List<String>> details) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getOutputStream(), new ErrorResponse(
                LocalDateTime.now(), status.value(), message, request.getRequestURI(), details));
    }
}

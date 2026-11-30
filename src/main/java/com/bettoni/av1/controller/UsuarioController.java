package com.bettoni.av1.controller;

import com.bettoni.av1.validation.OnCreate;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;

import com.bettoni.av1.dtos.UsuarioRecordDto;
import com.bettoni.av1.dtos.AbrigoResponseDto;
import com.bettoni.av1.dtos.UsuarioResponseDto;
import com.bettoni.av1.models.Usuario;
import com.bettoni.av1.service.AbrigoService;
import com.bettoni.av1.service.UsuarioService;
import com.bettoni.av1.security.AuthorizationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/usuario")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final AbrigoService abrigoService;
    private final AuthorizationService authorizationService;

    public UsuarioController(
            UsuarioService usuarioService,
            AbrigoService abrigoService,
            AuthorizationService authorizationService) {
        this.usuarioService = usuarioService;
        this.abrigoService = abrigoService;
        this.authorizationService = authorizationService;
    }

    @PostMapping
    public ResponseEntity<UsuarioResponseDto> create(
            @RequestBody @Validated(OnCreate.class) UsuarioRecordDto usuario) {
        Usuario usuarioSalvo = usuarioService.create(usuario);

        return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioResponseDto.from(usuarioSalvo));
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResponseDto>> findAll() {
        List<UsuarioResponseDto> usuarios = usuarioService.findAll().stream()
                .map(UsuarioResponseDto::from)
                .toList();
        return ResponseEntity.status(HttpStatus.OK).body(usuarios);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDto> findById(@PathVariable UUID id) {
        authorizationService.requireCanReadOrUpdateUser(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(UsuarioResponseDto.from(usuarioService.findById(id)));
    }

    @GetMapping("/{id}/abrigos")
    public ResponseEntity<List<AbrigoResponseDto>> findAbrigosByUsuario(@PathVariable UUID id) {
        authorizationService.requireCanReadOrUpdateUser(id);
        List<AbrigoResponseDto> abrigos = abrigoService.findByUsuarioId(id).stream()
                .map(AbrigoResponseDto::from)
                .toList();
        return ResponseEntity.status(HttpStatus.OK).body(abrigos);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(
            @PathVariable UUID id,
            @RequestBody @Valid UsuarioRecordDto usuario) {
        authorizationService.requireCanUpdateUser(id, usuario);
            usuarioService.update(id, usuario, authorizationService.isAdmin());

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        authorizationService.requireCanReadOrUpdateUser(id);
        usuarioService.delete(id);

        return ResponseEntity.noContent().build();
    }

}

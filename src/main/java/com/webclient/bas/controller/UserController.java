package com.webclient.bas.controller;

import com.webclient.bas.dto.UserResponseDto;
import com.webclient.bas.entity.User;
import com.webclient.bas.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RequestMapping("/users")
@RestController
@Tag(name = "Usuarios", description = "Endpoints protegidos para consultar perfiles y usuarios registrados")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Endpoint protegido para consultar el usuario autenticado actualmente
     */
    @GetMapping("/me")
    @Operation(summary = "Obtener perfil del usuario autenticado")
    public ResponseEntity<UserResponseDto> authenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) authentication.getPrincipal();
        return ResponseEntity.ok(UserResponseDto.fromUser(currentUser));
    }

    /**
     * Endpoint protegido para listar todos los usuarios
     */
    @GetMapping
    @Operation(summary = "Listar todos los usuarios registrados")
    public ResponseEntity<List<UserResponseDto>> allUsers() {
        List<UserResponseDto> users = userRepository.findAll()
                .stream()
                .map(UserResponseDto::fromUser)
                .toList();
        return ResponseEntity.ok(users);
    }

    /**
     * Endpoint protegido para consultar el total de usuarios registrados
     */
    @GetMapping("/count")
    @Operation(summary = "Obtener el conteo total de usuarios")
    public ResponseEntity<Map<String, Long>> countUsers() {
        return ResponseEntity.ok(Map.of("totalUsers", userRepository.count()));
    }
}


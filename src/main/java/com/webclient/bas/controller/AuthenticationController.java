package com.webclient.bas.controller;

import com.webclient.bas.dto.LoginResponse;
import com.webclient.bas.dto.LoginUserDto;
import com.webclient.bas.dto.RegisterUserDto;
import com.webclient.bas.dto.UserResponseDto;
import com.webclient.bas.entity.User;
import com.webclient.bas.service.AuthenticationService;
import com.webclient.bas.service.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RequestMapping("/auth")
@RestController
@Tag(name = "Autenticación", description = "Registro de usuarios e inicio de sesión con JWT")
@SecurityRequirements
public class AuthenticationController {

    private final JwtService jwtService;
    private final AuthenticationService authenticationService;

    public AuthenticationController(JwtService jwtService, AuthenticationService authenticationService) {
        this.jwtService = jwtService;
        this.authenticationService = authenticationService;
    }

    @GetMapping("/signup")
    @Operation(summary = "Información del endpoint de registro")
    public ResponseEntity<Map<String, String>> signupInfo() {
        return ResponseEntity.ok(Map.of(
                "mensaje", "Este es un endpoint REST. Para registrarte debes enviar una peticion HTTP POST con un body JSON.",
                "metodo_requerido", "POST",
                "ejemplo_body", "{\"fullName\":\"Tu Nombre\", \"email\":\"usuario@example.com\", \"password\":\"password123\"}"
        ));
    }

    @PostMapping("/signup")
    @Operation(summary = "Registrar un nuevo usuario")
    public ResponseEntity<UserResponseDto> register(@Valid @RequestBody RegisterUserDto registerUserDto) {
        User registeredUser = authenticationService.signup(registerUserDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(UserResponseDto.fromUser(registeredUser));
    }

    @GetMapping("/login")
    @Operation(summary = "Información del endpoint de inicio de sesión")
    public ResponseEntity<Map<String, String>> loginInfo() {
        return ResponseEntity.ok(Map.of(
                "mensaje", "Este es un endpoint REST. Para iniciar sesion debes enviar una peticion HTTP POST con tu email y password en un body JSON.",
                "metodo_requerido", "POST",
                "ejemplo_body", "{\"email\":\"usuario@example.com\", \"password\":\"password123\"}"
        ));
    }

    @PostMapping("/login")
    @Operation(summary = "Autenticar usuario y obtener token JWT")
    public ResponseEntity<LoginResponse> authenticate(@Valid @RequestBody LoginUserDto loginUserDto) {
        User authenticatedUser = authenticationService.authenticate(loginUserDto);

        String jwtToken = jwtService.generateToken(authenticatedUser);

        LoginResponse loginResponse = new LoginResponse()
                .setToken(jwtToken)
                .setTokenType("Bearer")
                .setExpiresIn(jwtService.getExpirationTime())
                .setUser(UserResponseDto.fromUser(authenticatedUser));

        return ResponseEntity.ok(loginResponse);
    }
}

package com.webclient.bas.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@Tag(name = "Inicio y Estado", description = "Estado general y portal de bienvenida de la API")
@SecurityRequirements
public class HomeController {

    private static final MediaType TEXT_HTML_UTF8 = new MediaType("text", "html", StandardCharsets.UTF_8);

    @GetMapping("/")
    @Operation(summary = "Portal de inicio o estado JSON según el encabezado Accept")
    public ResponseEntity<?> home(@RequestHeader(value = HttpHeaders.ACCEPT, required = false) String acceptHeader)
            throws IOException {
        if (acceptHeader != null && acceptHeader.contains(MediaType.TEXT_HTML_VALUE)) {
            ClassPathResource resource = new ClassPathResource("static/index.html");
            try (InputStream inputStream = resource.getInputStream()) {
                String html = StreamUtils.copyToString(inputStream, StandardCharsets.UTF_8);
                return ResponseEntity.ok()
                        .contentType(TEXT_HTML_UTF8)
                        .body(html);
            }
        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(buildStatusResponse());
    }

    @GetMapping("/api/status")
    @Operation(summary = "Consultar el estado y resumen de endpoints de la API")
    public ResponseEntity<Map<String, Object>> apiStatus() {
        return ResponseEntity.ok(buildStatusResponse());
    }

    private Map<String, Object> buildStatusResponse() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "ONLINE");
        response.put("service", "Spring Security JWT API");
        response.put("version", "1.1.0");
        response.put("timestamp", Instant.now().toString());
        response.put("message", "API de Spring Security con JWT funcionando correctamente");
        response.put("swagger_ui", "/swagger-ui/index.html");
        response.put("endpoints_publicos", List.of(
                "GET /api/status (Estado general de la API)",
                "POST /auth/signup (Registro de usuario)",
                "POST /auth/login (Inicio de sesión y obtención del Token JWT)"
        ));
        response.put("endpoints_protegidos", List.of(
                "GET /users/me (Requiere Header Authorization: Bearer <token>)",
                "GET /users (Requiere Header Authorization: Bearer <token>)",
                "GET /users/count (Requiere Header Authorization: Bearer <token>)"
        ));
        return response;
    }
}

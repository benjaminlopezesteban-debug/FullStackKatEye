package com.example.katEye.modulos.usuarios.auth.controller;
import org.springframework.http.MediaType;

import com.example.katEye.modulos.usuarios.auth.dto.LoginRequest;
import com.example.katEye.modulos.usuarios.auth.dto.TokenResponse;
import com.example.katEye.modulos.usuarios.auth.service.AuthService;
import com.example.katEye.modulos.usuarios.usuario.dto.RegistroRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Usuarios", description = "Autenticación y sesión")
@RestController
@RequestMapping(value = "/api/v1/auth", produces = MediaType.APPLICATION_JSON_VALUE)
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Registra un usuario", description = "Registra un usuario con correo de dominio permitido y contraseña de 4 a 10 caracteres. Devuelve el token JWT. Operación pública.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuario registrado y token emitido"),
            @ApiResponse(responseCode = "400", ref = "#/components/responses/Error400"),
            @ApiResponse(responseCode = "409", ref = "#/components/responses/Error409")
    })
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public TokenResponse registrar(@Valid @RequestBody RegistroRequest request, HttpServletRequest httpRequest) {
        return authService.registrar(request, httpRequest);
    }

    @Operation(summary = "Inicia sesión", description = "Valida credenciales y devuelve el token JWT. Operación pública.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Token emitido"),
            @ApiResponse(responseCode = "400", ref = "#/components/responses/Error400"),
            @ApiResponse(responseCode = "401", ref = "#/components/responses/Error401")
    })
    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        return authService.login(request, httpRequest);
    }

    @Operation(summary = "Cierra sesión", description = "Cierra la sesión del usuario autenticado. Requiere token JWT.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Sesión cerrada"),
            @ApiResponse(responseCode = "401", ref = "#/components/responses/Error401")
    })
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/logout")
    public Map<String, String> logout() {
        return Map.of("mensaje", authService.logout());
    }
}

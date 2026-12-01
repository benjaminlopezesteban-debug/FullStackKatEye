package com.example.katEye.modulos.usuarios.recuperacion.controller;
import org.springframework.http.MediaType;

import com.example.katEye.modulos.usuarios.recuperacion.dto.RecuperacionRequest;
import com.example.katEye.modulos.usuarios.recuperacion.dto.RecuperacionResponse;
import com.example.katEye.modulos.usuarios.recuperacion.dto.RestablecerPasswordRequest;
import com.example.katEye.modulos.usuarios.recuperacion.dto.TokenValidacionResponse;
import com.example.katEye.modulos.usuarios.recuperacion.service.RecuperacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Usuarios", description = "Recuperación de contraseña")
@RestController
@RequestMapping(value = "/api/v1/recuperacion", produces = MediaType.APPLICATION_JSON_VALUE)
public class RecuperacionController {

    private final RecuperacionService recuperacionService;

    public RecuperacionController(RecuperacionService recuperacionService) {
        this.recuperacionService = recuperacionService;
    }

    @Operation(summary = "Solicita recuperación de contraseña", description = "Genera un token de recuperación para el correo indicado. Operación pública.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Solicitud registrada"),
            @ApiResponse(responseCode = "400", ref = "#/components/responses/Error400")
    })
    @PostMapping("/solicitar")
    public RecuperacionResponse solicitar(@Valid @RequestBody RecuperacionRequest request, HttpServletRequest httpRequest) {
        return recuperacionService.solicitar(request, httpRequest);
    }

    @Operation(summary = "Valida un token de recuperación", description = "Verifica si el token de recuperación es válido. Operación pública.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Token validado"),
            @ApiResponse(responseCode = "400", ref = "#/components/responses/Error400")
    })
    @GetMapping("/validar")
    public TokenValidacionResponse validar(
            @Parameter(description = "Token de recuperación") @RequestParam String token) {
        return recuperacionService.validar(token);
    }

    @Operation(summary = "Restablece la contraseña", description = "Restablece la contraseña usando un token válido. Operación pública.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contraseña actualizada"),
            @ApiResponse(responseCode = "400", ref = "#/components/responses/Error400")
    })
    @PostMapping("/restablecer")
    public Map<String, String> restablecer(@Valid @RequestBody RestablecerPasswordRequest request) {
        recuperacionService.restablecer(request);
        return Map.of("mensaje", "Contrasena actualizada");
    }
}

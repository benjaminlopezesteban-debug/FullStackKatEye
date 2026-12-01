package com.example.katEye.modulos.usuarios.intentoacceso.controller;
import org.springframework.http.MediaType;

import com.example.katEye.modulos.usuarios.intentoacceso.dto.IntentoAccesoResponse;
import com.example.katEye.modulos.usuarios.intentoacceso.service.IntentoAccesoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Usuarios", description = "Intentos de acceso")
@RestController
@RequestMapping(value = "/api/v1/intentos-acceso", produces = MediaType.APPLICATION_JSON_VALUE)
public class IntentoAccesoController {

    private final IntentoAccesoService intentoAccesoService;

    public IntentoAccesoController(IntentoAccesoService intentoAccesoService) {
        this.intentoAccesoService = intentoAccesoService;
    }

    @Operation(summary = "Lista intentos de acceso", description = "Devuelve el historial de intentos de acceso. Requiere rol ADMINISTRADOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Intentos encontrados"),
            @ApiResponse(responseCode = "403", ref = "#/components/responses/Error403")
    })
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public List<IntentoAccesoResponse> listar() {
        return intentoAccesoService.listar();
    }
}

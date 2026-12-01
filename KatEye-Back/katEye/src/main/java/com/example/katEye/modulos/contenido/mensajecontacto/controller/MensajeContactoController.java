package com.example.katEye.modulos.contenido.mensajecontacto.controller;
import org.springframework.http.MediaType;

import com.example.katEye.modulos.contenido.mensajecontacto.dto.CambiarEstadoMensajeRequest;
import com.example.katEye.modulos.contenido.mensajecontacto.dto.MensajeContactoRequest;
import com.example.katEye.modulos.contenido.mensajecontacto.dto.MensajeContactoResponse;
import com.example.katEye.modulos.contenido.mensajecontacto.entity.EstadoMensaje;
import com.example.katEye.modulos.contenido.mensajecontacto.service.MensajeContactoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Contenido", description = "Mensajes de contacto")
@RestController
@RequestMapping(value = "/api/v1/contacto", produces = MediaType.APPLICATION_JSON_VALUE)
public class MensajeContactoController {

    private final MensajeContactoService mensajeContactoService;

    public MensajeContactoController(MensajeContactoService mensajeContactoService) {
        this.mensajeContactoService = mensajeContactoService;
    }

    @Operation(summary = "Envía un mensaje de contacto", description = "Registra un mensaje de contacto. El correo es opcional y se guarda como NULL cuando no se informa. Operación pública.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Mensaje registrado"),
            @ApiResponse(responseCode = "400", ref = "#/components/responses/Error400")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MensajeContactoResponse enviar(@Valid @RequestBody MensajeContactoRequest request) {
        return mensajeContactoService.enviar(request);
    }

    @Operation(summary = "Lista mensajes de contacto", description = "Devuelve los mensajes registrados, con filtro opcional por estado. Requiere rol ADMINISTRADOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mensajes encontrados"),
            @ApiResponse(responseCode = "403", ref = "#/components/responses/Error403")
    })
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public List<MensajeContactoResponse> listar(
            @Parameter(description = "Estado del mensaje") @RequestParam(required = false) EstadoMensaje estado) {
        return mensajeContactoService.listar(estado);
    }

    @Operation(summary = "Obtiene un mensaje de contacto", description = "Devuelve el detalle de un mensaje. Requiere rol ADMINISTRADOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mensaje encontrado"),
            @ApiResponse(responseCode = "403", ref = "#/components/responses/Error403"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public MensajeContactoResponse obtener(
            @Parameter(description = "ID del mensaje") @PathVariable Long id) {
        return mensajeContactoService.obtener(id);
    }

    @Operation(summary = "Cambia el estado de un mensaje", description = "Actualiza el estado del mensaje (NUEVO, LEIDO o RESPONDIDO). Requiere rol ADMINISTRADOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado actualizado"),
            @ApiResponse(responseCode = "400", ref = "#/components/responses/Error400"),
            @ApiResponse(responseCode = "403", ref = "#/components/responses/Error403"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @SecurityRequirement(name = "bearerAuth")
    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public MensajeContactoResponse cambiarEstado(
            @Parameter(description = "ID del mensaje") @PathVariable Long id,
            @Valid @RequestBody CambiarEstadoMensajeRequest request) {
        return mensajeContactoService.cambiarEstado(
                id, EstadoMensaje.valueOf(request.estado()));
    }
}

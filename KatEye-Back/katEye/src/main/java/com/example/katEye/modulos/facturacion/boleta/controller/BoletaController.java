package com.example.katEye.modulos.facturacion.boleta.controller;
import org.springframework.http.MediaType;

import com.example.katEye.modulos.facturacion.boleta.dto.BoletaResponse;
import com.example.katEye.modulos.facturacion.boleta.dto.EmitirBoletaRequest;
import com.example.katEye.modulos.facturacion.boleta.service.BoletaService;
import com.example.katEye.modulos.facturacion.detalleboleta.dto.DetalleBoletaResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Facturación", description = "Boletas y ventas")
@RestController
@RequestMapping(value = "/api/v1/boletas", produces = MediaType.APPLICATION_JSON_VALUE)
public class BoletaController {

    private final BoletaService boletaService;

    public BoletaController(BoletaService boletaService) {
        this.boletaService = boletaService;
    }

    @Operation(summary = "Lista boletas", description = "Devuelve todas las boletas emitidas. Requiere autenticación.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Boletas encontradas"),
            @ApiResponse(responseCode = "401", ref = "#/components/responses/Error401")
    })
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping
    public List<BoletaResponse> listar() {
        return boletaService.listar();
    }

    @Operation(summary = "Emite una boleta", description = "Emite una boleta manual para un pedido y RUT receptor. Requiere autenticación.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Boleta emitida"),
            @ApiResponse(responseCode = "400", ref = "#/components/responses/Error400"),
            @ApiResponse(responseCode = "401", ref = "#/components/responses/Error401"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404"),
            @ApiResponse(responseCode = "409", ref = "#/components/responses/Error409")
    })
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BoletaResponse emitir(@Valid @RequestBody EmitirBoletaRequest request) {
        return boletaService.emitirManual(request.pedidoId(), request.rutReceptor());
    }

    @Operation(summary = "Obtiene una boleta por folio", description = "Devuelve la boleta por folio. Permite validar con el correo del receptor. Operación pública.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Boleta encontrada"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @GetMapping("/{folio}")
    public BoletaResponse obtener(
            @Parameter(description = "Folio de la boleta") @PathVariable String folio,
            @Parameter(description = "Correo del receptor") @RequestParam(required = false) String correo) {
        return boletaService.obtenerPorFolio(folio, correo);
    }

    @Operation(summary = "Lista el detalle de una boleta", description = "Devuelve el detalle de la boleta. Permite validar con el correo del receptor. Operación pública.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Detalle encontrado"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @GetMapping("/{id}/detalle")
    public List<DetalleBoletaResponse> listarDetalle(
            @Parameter(description = "ID de la boleta") @PathVariable Long id,
            @Parameter(description = "Correo del receptor") @RequestParam(required = false) String correo) {
        return boletaService.listarDetalle(id, correo);
    }

    @Operation(summary = "Anula una boleta", description = "Anula la boleta por folio. Requiere autenticación.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Boleta anulada"),
            @ApiResponse(responseCode = "401", ref = "#/components/responses/Error401"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404"),
            @ApiResponse(responseCode = "409", ref = "#/components/responses/Error409")
    })
    @SecurityRequirement(name = "bearerAuth")
    @PatchMapping("/{folio}/anular")
    public BoletaResponse anular(
            @Parameter(description = "Folio de la boleta") @PathVariable String folio) {
        return boletaService.anular(folio);
    }
}

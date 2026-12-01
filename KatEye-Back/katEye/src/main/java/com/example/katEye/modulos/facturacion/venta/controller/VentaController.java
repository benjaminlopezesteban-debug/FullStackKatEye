package com.example.katEye.modulos.facturacion.venta.controller;
import org.springframework.http.MediaType;

import com.example.katEye.modulos.facturacion.venta.dto.VentaResponse;
import com.example.katEye.modulos.facturacion.venta.service.VentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Facturación", description = "Boletas y ventas")
@RestController
@RequestMapping(value = "/api/v1/ventas", produces = MediaType.APPLICATION_JSON_VALUE)
public class VentaController {

    private final VentaService ventaService;

    public VentaController(VentaService ventaService) {
        this.ventaService = ventaService;
    }

    @Operation(summary = "Lista ventas", description = "Devuelve todas las ventas registradas. Requiere autenticación.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ventas encontradas"),
            @ApiResponse(responseCode = "401", ref = "#/components/responses/Error401")
    })
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping
    public List<VentaResponse> listar() {
        return ventaService.listar();
    }

    @Operation(summary = "Obtiene una venta", description = "Devuelve una venta por ID. Permite validar con el correo del receptor.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Venta encontrada"),
            @ApiResponse(responseCode = "401", ref = "#/components/responses/Error401"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/{id}")
    public VentaResponse obtener(
            @Parameter(description = "ID de la venta") @PathVariable Long id,
            @Parameter(description = "Correo del receptor") @RequestParam(required = false) String correo) {
        return ventaService.obtener(id, correo);
    }

    @Operation(summary = "Obtiene la venta de un pedido", description = "Devuelve la venta asociada al pedido. Permite validar con el correo del receptor.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Venta encontrada"),
            @ApiResponse(responseCode = "401", ref = "#/components/responses/Error401"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/pedido/{pedidoId}")
    public VentaResponse obtenerPorPedido(
            @Parameter(description = "ID del pedido") @PathVariable Long pedidoId,
            @Parameter(description = "Correo del receptor") @RequestParam(required = false) String correo) {
        return ventaService.obtenerPorPedido(pedidoId, correo);
    }

    @Operation(summary = "Anula una venta", description = "Anula la venta por ID. Requiere autenticación.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Venta anulada"),
            @ApiResponse(responseCode = "401", ref = "#/components/responses/Error401"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404"),
            @ApiResponse(responseCode = "409", ref = "#/components/responses/Error409")
    })
    @SecurityRequirement(name = "bearerAuth")
    @PatchMapping("/{id}/anular")
    public VentaResponse anular(@Parameter(description = "ID de la venta") @PathVariable Long id) {
        return ventaService.anular(id);
    }
}

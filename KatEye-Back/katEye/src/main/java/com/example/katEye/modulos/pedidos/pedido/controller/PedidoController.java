package com.example.katEye.modulos.pedidos.pedido.controller;
import org.springframework.http.MediaType;

import com.example.katEye.modulos.pedidos.historial.dto.HistorialEstadoResponse;
import com.example.katEye.modulos.pedidos.pedido.dto.CambiarEstadoRequest;
import com.example.katEye.modulos.pedidos.pedido.dto.PedidoProductoResponse;
import com.example.katEye.modulos.pedidos.pedido.dto.PedidoResponse;
import com.example.katEye.modulos.pedidos.pedido.dto.SeguimientoRequest;
import com.example.katEye.modulos.pedidos.pedido.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Pedidos", description = "Pedidos, estados y seguimiento")
@RestController
@RequestMapping(value = "/api/v1/pedidos", produces = MediaType.APPLICATION_JSON_VALUE)
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @Operation(summary = "Lista pedidos", description = "Devuelve todos los pedidos. Requiere rol ADMINISTRADOR o VENDEDOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pedidos encontrados"),
            @ApiResponse(responseCode = "403", ref = "#/components/responses/Error403")
    })
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public List<PedidoResponse> listar() {
        return pedidoService.listar();
    }

    @Operation(summary = "Lista pedidos propios", description = "Devuelve los pedidos del usuario autenticado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pedidos encontrados"),
            @ApiResponse(responseCode = "401", ref = "#/components/responses/Error401")
    })
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/mios")
    public List<PedidoResponse> listarMios() {
        return pedidoService.listarMios();
    }

    @Operation(summary = "Obtiene un pedido", description = "Devuelve un pedido por número. Requiere autenticación.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pedido encontrado"),
            @ApiResponse(responseCode = "401", ref = "#/components/responses/Error401"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/{numero}")
    public PedidoResponse obtener(
            @Parameter(description = "Número del pedido") @PathVariable String numero) {
        return pedidoService.obtener(numero);
    }

    @Operation(summary = "Consulta un pedido como invitado", description = "Permite consultar un pedido sin sesión usando el número y, opcionalmente, el correo de contacto. Operación pública.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pedido encontrado"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @GetMapping("/{numero}/invitado")
    public PedidoResponse obtenerInvitado(
            @Parameter(description = "Número del pedido") @PathVariable String numero,
            @Parameter(description = "Correo de contacto del pedido") @RequestParam(required = false) String correo) {
        return pedidoService.obtenerInvitado(numero, correo);
    }

    @Operation(summary = "Cambia el estado de un pedido", description = "Aplica una transición de estado validada. Requiere rol ADMINISTRADOR o VENDEDOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado actualizado"),
            @ApiResponse(responseCode = "400", ref = "#/components/responses/Error400"),
            @ApiResponse(responseCode = "403", ref = "#/components/responses/Error403"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404"),
            @ApiResponse(responseCode = "409", ref = "#/components/responses/Error409")
    })
    @SecurityRequirement(name = "bearerAuth")
    @PatchMapping("/{numero}/estado")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public PedidoResponse cambiarEstado(
            @Parameter(description = "Número del pedido") @PathVariable String numero,
            @Valid @RequestBody CambiarEstadoRequest request) {
        return pedidoService.cambiarEstado(numero, request.estado(), request.motivo());
    }

    @Operation(summary = "Cancela un pedido", description = "Cancela el pedido y libera el stock reservado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pedido cancelado"),
            @ApiResponse(responseCode = "401", ref = "#/components/responses/Error401"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404"),
            @ApiResponse(responseCode = "409", ref = "#/components/responses/Error409")
    })
    @SecurityRequirement(name = "bearerAuth")
    @PatchMapping("/{numero}/cancelar")
    public PedidoResponse cancelar(
            @Parameter(description = "Número del pedido") @PathVariable String numero) {
        return pedidoService.cancelar(numero, "Pedido cancelado");
    }

    @Operation(summary = "Registra el seguimiento", description = "Registra transportista y código de seguimiento. Requiere rol ADMINISTRADOR o VENDEDOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Seguimiento registrado"),
            @ApiResponse(responseCode = "400", ref = "#/components/responses/Error400"),
            @ApiResponse(responseCode = "403", ref = "#/components/responses/Error403"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @SecurityRequirement(name = "bearerAuth")
    @PatchMapping("/{numero}/seguimiento")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public PedidoResponse registrarSeguimiento(
            @Parameter(description = "Número del pedido") @PathVariable String numero,
            @Valid @RequestBody SeguimientoRequest request) {
        return pedidoService.registrarSeguimiento(
                numero, request.transportista(), request.codigoSeguimiento());
    }

    @Operation(summary = "Lista las líneas del pedido", description = "Devuelve los productos del pedido con cantidades y precios.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Líneas encontradas"),
            @ApiResponse(responseCode = "401", ref = "#/components/responses/Error401"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/{id}/productos")
    public List<PedidoProductoResponse> listarLineas(
            @Parameter(description = "ID del pedido") @PathVariable Long id) {
        return pedidoService.listarLineas(id);
    }

    @Operation(summary = "Lista el historial del pedido", description = "Devuelve el historial de cambios de estado del pedido.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Historial encontrado"),
            @ApiResponse(responseCode = "401", ref = "#/components/responses/Error401"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/{id}/historial")
    public List<HistorialEstadoResponse> listarHistorial(
            @Parameter(description = "ID del pedido") @PathVariable Long id) {
        return pedidoService.listarHistorial(id);
    }
}

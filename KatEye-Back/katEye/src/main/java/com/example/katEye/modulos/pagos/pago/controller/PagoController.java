package com.example.katEye.modulos.pagos.pago.controller;
import org.springframework.http.MediaType;

import com.example.katEye.modulos.pagos.pago.dto.PagoRequest;
import com.example.katEye.modulos.pagos.pago.dto.PagoResponse;
import com.example.katEye.modulos.pagos.pago.service.PagoService;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Pagos", description = "Simulación y reintento de pagos")
@RestController
@RequestMapping(value = "/api/v1/pagos", produces = MediaType.APPLICATION_JSON_VALUE)
public class PagoController {

    private final PagoService pagoService;

    public PagoController(PagoService pagoService) {
        this.pagoService = pagoService;
    }

    @Operation(summary = "Simula un pago", description = "Simula el pago de un pedido. El resultado configurado puede ser APROBADA o RECHAZADA. Requiere Idempotency-Key. Operación pública.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Pago registrado"),
            @ApiResponse(responseCode = "400", ref = "#/components/responses/Error400"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404"),
            @ApiResponse(responseCode = "409", ref = "#/components/responses/Error409")
    })
    @PostMapping("/simular")
    @ResponseStatus(HttpStatus.CREATED)
    public PagoResponse simular(
            @Parameter(description = "Clave de idempotencia de la operación") @RequestHeader("Idempotency-Key") String clave,
            @Valid @RequestBody PagoRequest request) {
        return pagoService.simular(clave, request);
    }

    @Operation(summary = "Lista pagos", description = "Devuelve todas las transacciones ordenadas por fecha descendente. Requiere rol ADMINISTRADOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pagos encontrados"),
            @ApiResponse(responseCode = "403", ref = "#/components/responses/Error403")
    })
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public List<PagoResponse> listar() {
        return pagoService.listar();
    }

    @Operation(summary = "Obtiene un pago", description = "Devuelve un pago por ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pago encontrado"),
            @ApiResponse(responseCode = "401", ref = "#/components/responses/Error401"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/{id}")
    public PagoResponse obtener(@Parameter(description = "ID del pago") @PathVariable Long id) {
        return pagoService.obtener(id);
    }

    @Operation(summary = "Lista pagos de un pedido", description = "Devuelve los pagos asociados al número de pedido.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pagos encontrados"),
            @ApiResponse(responseCode = "401", ref = "#/components/responses/Error401"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/pedido/{numero}")
    public List<PagoResponse> listarPorPedido(
            @Parameter(description = "Número del pedido") @PathVariable String numero) {
        return pagoService.listarPorPedido(numero);
    }

    @Operation(summary = "Reintenta un pago", description = "Reintenta el pago de un pedido rechazado. Reutiliza la clave de idempotencia solo si falló la red. Operación pública.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Reintento registrado"),
            @ApiResponse(responseCode = "400", ref = "#/components/responses/Error400"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404"),
            @ApiResponse(responseCode = "409", ref = "#/components/responses/Error409")
    })
    @PostMapping("/{numero}/reintentar")
    @ResponseStatus(HttpStatus.CREATED)
    public PagoResponse reintentar(
            @Parameter(description = "Número del pedido") @PathVariable String numero,
            @Parameter(description = "Correo del invitado para validar el pedido") @RequestParam(required = false) String correo,
            @Parameter(description = "Clave de idempotencia de la operación") @RequestHeader("Idempotency-Key") String clave) {
        return pagoService.reintentar(numero, correo, clave);
    }
}

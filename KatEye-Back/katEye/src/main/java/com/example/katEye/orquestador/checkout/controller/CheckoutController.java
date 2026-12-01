package com.example.katEye.orquestador.checkout.controller;
import org.springframework.http.MediaType;

import com.example.katEye.orquestador.checkout.dto.CheckoutRequest;
import com.example.katEye.orquestador.checkout.dto.CheckoutResponse;
import com.example.katEye.orquestador.checkout.service.CheckoutOrquestador;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Checkout", description = "Orquestación de la compra")
@RestController
@RequestMapping(value = "/api/v1/checkout", produces = MediaType.APPLICATION_JSON_VALUE)
public class CheckoutController {

    private final CheckoutOrquestador checkoutOrquestador;

    public CheckoutController(CheckoutOrquestador checkoutOrquestador) {
        this.checkoutOrquestador = checkoutOrquestador;
    }

    @Operation(summary = "Confirma la compra", description = "Crea el pedido en estado PENDIENTE_PAGO, reserva stock y calcula totales. Requiere la cabecera Idempotency-Key para evitar duplicados. Operación pública.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Pedido creado"),
            @ApiResponse(responseCode = "400", ref = "#/components/responses/Error400"),
            @ApiResponse(responseCode = "409", ref = "#/components/responses/Error409")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CheckoutResponse confirmar(
            @Parameter(description = "Clave de idempotencia de la operación") @RequestHeader("Idempotency-Key") String clave,
            @Valid @RequestBody CheckoutRequest request) {
        return checkoutOrquestador.confirmar(clave, request);
    }
}

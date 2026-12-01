package com.example.katEye.modulos.catalogo.movimientostock.controller;
import org.springframework.http.MediaType;

import com.example.katEye.modulos.catalogo.movimientostock.dto.MovimientoStockResponse;
import com.example.katEye.modulos.catalogo.movimientostock.service.MovimientoStockService;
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

@Tag(name = "Catálogo", description = "Movimientos de stock")
@RestController
@RequestMapping(value = "/api/v1/movimientos-stock", produces = MediaType.APPLICATION_JSON_VALUE)
public class MovimientoStockController {

    private final MovimientoStockService movimientoStockService;

    public MovimientoStockController(MovimientoStockService movimientoStockService) {
        this.movimientoStockService = movimientoStockService;
    }

    @Operation(summary = "Lista movimientos de stock", description = "Devuelve el historial de movimientos de stock. Requiere rol ADMINISTRADOR o VENDEDOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Movimientos encontrados"),
            @ApiResponse(responseCode = "403", ref = "#/components/responses/Error403")
    })
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public List<MovimientoStockResponse> listar() {
        return movimientoStockService.listar();
    }
}

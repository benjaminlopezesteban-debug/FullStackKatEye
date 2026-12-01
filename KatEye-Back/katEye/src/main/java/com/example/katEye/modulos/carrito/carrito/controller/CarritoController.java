package com.example.katEye.modulos.carrito.carrito.controller;
import org.springframework.http.MediaType;

import com.example.katEye.modulos.carrito.carrito.dto.ActualizarCantidadRequest;
import com.example.katEye.modulos.carrito.carrito.dto.CarritoItemResponse;
import com.example.katEye.modulos.carrito.carrito.dto.CarritoResponse;
import com.example.katEye.modulos.carrito.carrito.dto.CarritoValidacionResponse;
import com.example.katEye.modulos.carrito.carrito.dto.ItemCarritoRequest;
import com.example.katEye.modulos.carrito.carrito.dto.ValidarCarritoRequest;
import com.example.katEye.modulos.carrito.carrito.service.CarritoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Carrito", description = "Carrito de compras y validación de ítems")
@RestController
@RequestMapping(value = "/api/v1/carritos", produces = MediaType.APPLICATION_JSON_VALUE)
public class CarritoController {

    private final CarritoService carritoService;

    public CarritoController(CarritoService carritoService) {
        this.carritoService = carritoService;
    }

    @Operation(summary = "Obtiene o crea el carrito", description = "Devuelve el carrito del usuario autenticado y lo crea si no existe.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Carrito encontrado o creado"),
            @ApiResponse(responseCode = "401", ref = "#/components/responses/Error401")
    })
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping
    public CarritoResponse obtenerMio() {
        return carritoService.obtenerOCrear();
    }

    @Operation(summary = "Obtiene el carrito propio", description = "Alias de GET /carritos. Devuelve el carrito del usuario autenticado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Carrito encontrado"),
            @ApiResponse(responseCode = "401", ref = "#/components/responses/Error401")
    })
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/mio")
    public CarritoResponse obtenerMiCarrito() {
        return carritoService.obtenerOCrear();
    }

    @Operation(summary = "Obtiene un carrito por ID", description = "Devuelve el carrito indicado. El carrito debe pertenecer al usuario autenticado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Carrito encontrado"),
            @ApiResponse(responseCode = "401", ref = "#/components/responses/Error401"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/{id}")
    public CarritoResponse obtener(@Parameter(description = "ID del carrito") @PathVariable Long id) {
        return carritoService.obtener(id);
    }

    @Operation(summary = "Crea un carrito", description = "Crea el carrito del usuario autenticado si no existe.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Carrito creado"),
            @ApiResponse(responseCode = "401", ref = "#/components/responses/Error401")
    })
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    public CarritoResponse crear() {
        return carritoService.obtenerOCrear();
    }

    @Operation(summary = "Vacía un carrito", description = "Elimina todos los ítems del carrito indicado.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Carrito vaciado"),
            @ApiResponse(responseCode = "401", ref = "#/components/responses/Error401"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void vaciar(@Parameter(description = "ID del carrito") @PathVariable Long id) {
        carritoService.vaciar(id);
    }

    @Operation(summary = "Valida ítems del carrito", description = "Valida una lista de ítems contra el catálogo: confirma existencia, precio vigente y stock. Operación pública usada por el checkout.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Carrito validado"),
            @ApiResponse(responseCode = "400", ref = "#/components/responses/Error400"),
            @ApiResponse(responseCode = "409", ref = "#/components/responses/Error409")
    })
    @PostMapping("/validar")
    public CarritoValidacionResponse validar(@Valid @RequestBody ValidarCarritoRequest request) {
        return carritoService.validar(request.items());
    }

    @Operation(summary = "Lista ítems del carrito", description = "Devuelve los ítems del carrito indicado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ítems encontrados"),
            @ApiResponse(responseCode = "401", ref = "#/components/responses/Error401"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/{id}/items")
    public List<CarritoItemResponse> listarItems(@Parameter(description = "ID del carrito") @PathVariable Long id) {
        return carritoService.obtener(id).items();
    }

    @Operation(summary = "Agrega un ítem", description = "Agrega un producto al carrito. La cantidad se ajusta a min(10, stock disponible).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Ítem agregado"),
            @ApiResponse(responseCode = "400", ref = "#/components/responses/Error400"),
            @ApiResponse(responseCode = "401", ref = "#/components/responses/Error401"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404"),
            @ApiResponse(responseCode = "409", ref = "#/components/responses/Error409")
    })
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/{id}/items")
    @ResponseStatus(HttpStatus.CREATED)
    public CarritoResponse agregarItem(
            @Parameter(description = "ID del carrito") @PathVariable Long id,
            @Valid @RequestBody ItemCarritoRequest request) {
        return carritoService.agregarItem(id, request);
    }

    @Operation(summary = "Actualiza la cantidad de un ítem", description = "Actualiza la cantidad de un producto en el carrito, respetando el límite de min(10, stock).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cantidad actualizada"),
            @ApiResponse(responseCode = "400", ref = "#/components/responses/Error400"),
            @ApiResponse(responseCode = "401", ref = "#/components/responses/Error401"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404"),
            @ApiResponse(responseCode = "409", ref = "#/components/responses/Error409")
    })
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}/items/{productoId}")
    public CarritoResponse actualizarCantidad(
            @Parameter(description = "ID del carrito") @PathVariable Long id,
            @Parameter(description = "ID del producto") @PathVariable Long productoId,
            @Valid @RequestBody ActualizarCantidadRequest request) {
        return carritoService.actualizarCantidad(id, productoId, request.cantidad());
    }

    @Operation(summary = "Elimina un ítem", description = "Quita un producto del carrito.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ítem eliminado"),
            @ApiResponse(responseCode = "401", ref = "#/components/responses/Error401"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}/items/{productoId}")
    public CarritoResponse eliminarItem(
            @Parameter(description = "ID del carrito") @PathVariable Long id,
            @Parameter(description = "ID del producto") @PathVariable Long productoId) {
        return carritoService.eliminarItem(id, productoId);
    }
}

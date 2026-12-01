package com.example.katEye.modulos.catalogo.producto.controller;
import org.springframework.http.MediaType;

import com.example.katEye.modulos.catalogo.producto.dto.ProductoRequest;
import com.example.katEye.modulos.catalogo.producto.dto.ProductoResponse;
import com.example.katEye.modulos.catalogo.producto.dto.StockUpdateRequest;
import com.example.katEye.modulos.catalogo.producto.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Catálogo", description = "Productos: CRUD, filtros, stock crítico y relacionados")
@RestController
@RequestMapping(value = "/api/v1/productos", produces = MediaType.APPLICATION_JSON_VALUE)
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @Operation(summary = "Lista productos", description = "Devuelve los productos activos. Permite filtrar por categoría y rango de precio. El precio final considera la oferta vigente y marca el stock crítico cuando corresponde.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Productos encontrados"),
            @ApiResponse(responseCode = "400", ref = "#/components/responses/Error400")
    })
    @GetMapping
    public List<ProductoResponse> listar(
            @Parameter(description = "ID de la categoría") @RequestParam(required = false) Long categoriaId,
            @Parameter(description = "Precio mínimo") @RequestParam(required = false) BigDecimal precioMin,
            @Parameter(description = "Precio máximo") @RequestParam(required = false) BigDecimal precioMax) {
        return productoService.listar(categoriaId, precioMin, precioMax);
    }

    @Operation(summary = "Lista productos con stock crítico", description = "Devuelve los productos cuyo stock está en el umbral crítico. Requiere rol ADMINISTRADOR o VENDEDOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Productos con stock crítico"),
            @ApiResponse(responseCode = "403", ref = "#/components/responses/Error403")
    })
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/stock-critico")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public List<ProductoResponse> stockCritico() {
        return productoService.stockCritico();
    }

    @Operation(summary = "Obtiene un producto", description = "Devuelve el detalle del producto con precio final, oferta vigente y stock crítico.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto encontrado"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @GetMapping("/{id}")
    public ProductoResponse obtener(@Parameter(description = "ID del producto") @PathVariable Long id) {
        return productoService.obtener(id);
    }

    @Operation(summary = "Lista productos relacionados", description = "Devuelve productos de la misma categoría, excluyendo el producto consultado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Productos relacionados"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @GetMapping("/{id}/relacionados")
    public List<ProductoResponse> relacionados(@Parameter(description = "ID del producto") @PathVariable Long id) {
        return productoService.relacionados(id);
    }

    @Operation(summary = "Crea un producto", description = "Crea un producto con código único. Requiere rol ADMINISTRADOR o VENDEDOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Producto creado"),
            @ApiResponse(responseCode = "400", ref = "#/components/responses/Error400"),
            @ApiResponse(responseCode = "403", ref = "#/components/responses/Error403"),
            @ApiResponse(responseCode = "409", ref = "#/components/responses/Error409")
    })
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public ProductoResponse crear(@Valid @RequestBody ProductoRequest request) {
        return productoService.crear(request);
    }

    @Operation(summary = "Actualiza un producto", description = "Actualiza los datos de un producto existente. Requiere rol ADMINISTRADOR o VENDEDOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto actualizado"),
            @ApiResponse(responseCode = "400", ref = "#/components/responses/Error400"),
            @ApiResponse(responseCode = "403", ref = "#/components/responses/Error403"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public ProductoResponse actualizar(
            @Parameter(description = "ID del producto") @PathVariable Long id,
            @Valid @RequestBody ProductoRequest request) {
        return productoService.actualizar(id, request);
    }

    @Operation(summary = "Actualiza el stock", description = "Ajusta el stock del producto y registra el movimiento de stock correspondiente. Requiere rol ADMINISTRADOR o VENDEDOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Stock actualizado"),
            @ApiResponse(responseCode = "400", ref = "#/components/responses/Error400"),
            @ApiResponse(responseCode = "403", ref = "#/components/responses/Error403"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @SecurityRequirement(name = "bearerAuth")
    @PatchMapping("/{id}/stock")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public ProductoResponse actualizarStock(
            @Parameter(description = "ID del producto") @PathVariable Long id,
            @Valid @RequestBody StockUpdateRequest request) {
        return productoService.actualizarStock(id, request);
    }

    @Operation(summary = "Elimina un producto", description = "Elimina un producto existente. Requiere rol ADMINISTRADOR o VENDEDOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Producto eliminado"),
            @ApiResponse(responseCode = "403", ref = "#/components/responses/Error403"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public void eliminar(@Parameter(description = "ID del producto") @PathVariable Long id) {
        productoService.eliminar(id);
    }
}

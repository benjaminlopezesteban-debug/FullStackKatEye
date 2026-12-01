package com.example.katEye.modulos.catalogo.productoimagen.controller;
import org.springframework.http.MediaType;

import com.example.katEye.modulos.catalogo.productoimagen.dto.ProductoImagenRequest;
import com.example.katEye.modulos.catalogo.productoimagen.dto.ProductoImagenResponse;
import com.example.katEye.modulos.catalogo.productoimagen.service.ProductoImagenService;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Catálogo", description = "Imágenes asociadas a productos")
@RestController
@RequestMapping(value = "/api/v1/productos/{productoId}/imagenes", produces = MediaType.APPLICATION_JSON_VALUE)
public class ProductoImagenController {

    private final ProductoImagenService productoImagenService;

    public ProductoImagenController(ProductoImagenService productoImagenService) {
        this.productoImagenService = productoImagenService;
    }

    @Operation(summary = "Lista imágenes de un producto", description = "Devuelve las imágenes del producto ordenadas por su campo orden.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Imágenes del producto"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @GetMapping
    public List<ProductoImagenResponse> listar(
            @Parameter(description = "ID del producto") @PathVariable Long productoId) {
        return productoImagenService.listar(productoId);
    }

    @Operation(summary = "Agrega una imagen al producto", description = "Agrega una imagen al producto. Requiere rol ADMINISTRADOR o VENDEDOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Imagen agregada"),
            @ApiResponse(responseCode = "400", ref = "#/components/responses/Error400"),
            @ApiResponse(responseCode = "403", ref = "#/components/responses/Error403"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public ProductoImagenResponse agregar(
            @Parameter(description = "ID del producto") @PathVariable Long productoId,
            @Valid @RequestBody ProductoImagenRequest request) {
        return productoImagenService.agregar(productoId, request);
    }

    @Operation(summary = "Elimina una imagen del producto", description = "Elimina una imagen asociada al producto. Requiere rol ADMINISTRADOR o VENDEDOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Imagen eliminada"),
            @ApiResponse(responseCode = "403", ref = "#/components/responses/Error403"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{imagenId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public void eliminar(
            @Parameter(description = "ID del producto") @PathVariable Long productoId,
            @Parameter(description = "ID de la imagen") @PathVariable Long imagenId) {
        productoImagenService.eliminar(productoId, imagenId);
    }
}

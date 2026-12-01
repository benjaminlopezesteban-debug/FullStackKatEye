package com.example.katEye.modulos.catalogo.oferta.controller;
import org.springframework.http.MediaType;

import com.example.katEye.modulos.catalogo.oferta.dto.OfertaRequest;
import com.example.katEye.modulos.catalogo.oferta.dto.OfertaResponse;
import com.example.katEye.modulos.catalogo.oferta.service.OfertaService;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Catálogo", description = "Ofertas vigentes de productos")
@RestController
@RequestMapping(value = "/api/v1/ofertas", produces = MediaType.APPLICATION_JSON_VALUE)
public class OfertaController {

    private final OfertaService ofertaService;

    public OfertaController(OfertaService ofertaService) {
        this.ofertaService = ofertaService;
    }

    @Operation(summary = "Lista ofertas vigentes", description = "Devuelve las ofertas cuya vigencia cubre la fecha actual; el precio final del producto se calcula con ellas.")
    @ApiResponses(@ApiResponse(responseCode = "200", description = "Ofertas vigentes"))
    @GetMapping
    public List<OfertaResponse> listarVigentes() {
        return ofertaService.listarVigentes();
    }

    @Operation(summary = "Crea una oferta", description = "Crea una oferta con su rango de vigencia. Requiere rol ADMINISTRADOR o VENDEDOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Oferta creada"),
            @ApiResponse(responseCode = "400", ref = "#/components/responses/Error400"),
            @ApiResponse(responseCode = "403", ref = "#/components/responses/Error403"),
            @ApiResponse(responseCode = "409", ref = "#/components/responses/Error409")
    })
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public OfertaResponse crear(@Valid @RequestBody OfertaRequest request) {
        return ofertaService.crear(request);
    }

    @Operation(summary = "Actualiza una oferta", description = "Actualiza una oferta existente. Requiere rol ADMINISTRADOR o VENDEDOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Oferta actualizada"),
            @ApiResponse(responseCode = "400", ref = "#/components/responses/Error400"),
            @ApiResponse(responseCode = "403", ref = "#/components/responses/Error403"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public OfertaResponse actualizar(
            @Parameter(description = "ID de la oferta") @PathVariable Long id,
            @Valid @RequestBody OfertaRequest request) {
        return ofertaService.actualizar(id, request);
    }

    @Operation(summary = "Elimina una oferta", description = "Elimina una oferta existente. Requiere rol ADMINISTRADOR o VENDEDOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Oferta eliminada"),
            @ApiResponse(responseCode = "403", ref = "#/components/responses/Error403"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public void eliminar(@Parameter(description = "ID de la oferta") @PathVariable Long id) {
        ofertaService.eliminar(id);
    }
}

package com.example.katEye.modulos.contenido.entradablog.controller;
import org.springframework.http.MediaType;

import com.example.katEye.modulos.contenido.entradablog.dto.EntradaBlogRequest;
import com.example.katEye.modulos.contenido.entradablog.dto.EntradaBlogResponse;
import com.example.katEye.modulos.contenido.entradablog.dto.PublicacionRequest;
import com.example.katEye.modulos.contenido.entradablog.service.EntradaBlogService;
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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Contenido", description = "Entradas del blog")
@RestController
@RequestMapping(value = "/api/v1/blogs", produces = MediaType.APPLICATION_JSON_VALUE)
public class EntradaBlogController {

    private final EntradaBlogService entradaBlogService;

    public EntradaBlogController(EntradaBlogService entradaBlogService) {
        this.entradaBlogService = entradaBlogService;
    }

    @Operation(summary = "Lista entradas del blog", description = "Devuelve las entradas del blog. El filtro publicada permite separar publicadas de borradores.")
    @ApiResponses(@ApiResponse(responseCode = "200", description = "Entradas encontradas"))
    @GetMapping
    public List<EntradaBlogResponse> listar(
            @Parameter(description = "true para publicadas, false para borradores") @RequestParam(required = false) Boolean publicada) {
        return entradaBlogService.listar(publicada);
    }

    @Operation(summary = "Obtiene una entrada por slug", description = "Devuelve la entrada del blog identificada por su slug.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Entrada encontrada"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @GetMapping("/{slug}")
    public EntradaBlogResponse obtenerPorSlug(
            @Parameter(description = "Slug de la entrada") @PathVariable String slug) {
        return entradaBlogService.obtenerPorSlug(slug);
    }

    @Operation(summary = "Crea una entrada del blog", description = "Crea una entrada en estado borrador. Requiere rol ADMINISTRADOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Entrada creada"),
            @ApiResponse(responseCode = "400", ref = "#/components/responses/Error400"),
            @ApiResponse(responseCode = "403", ref = "#/components/responses/Error403"),
            @ApiResponse(responseCode = "409", ref = "#/components/responses/Error409")
    })
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public EntradaBlogResponse crear(@Valid @RequestBody EntradaBlogRequest request) {
        return entradaBlogService.crear(request);
    }

    @Operation(summary = "Actualiza una entrada del blog", description = "Actualiza una entrada existente. Requiere rol ADMINISTRADOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Entrada actualizada"),
            @ApiResponse(responseCode = "400", ref = "#/components/responses/Error400"),
            @ApiResponse(responseCode = "403", ref = "#/components/responses/Error403"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public EntradaBlogResponse actualizar(
            @Parameter(description = "ID de la entrada") @PathVariable Long id,
            @Valid @RequestBody EntradaBlogRequest request) {
        return entradaBlogService.actualizar(id, request);
    }

    @Operation(summary = "Cambia la publicación de una entrada", description = "Publica o despublica una entrada del blog. Requiere rol ADMINISTRADOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado de publicación actualizado"),
            @ApiResponse(responseCode = "400", ref = "#/components/responses/Error400"),
            @ApiResponse(responseCode = "403", ref = "#/components/responses/Error403"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @SecurityRequirement(name = "bearerAuth")
    @PatchMapping("/{id}/publicacion")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public EntradaBlogResponse cambiarPublicacion(
            @Parameter(description = "ID de la entrada") @PathVariable Long id,
            @Valid @RequestBody PublicacionRequest request) {
        return entradaBlogService.cambiarPublicacion(id, request.publicada());
    }
}

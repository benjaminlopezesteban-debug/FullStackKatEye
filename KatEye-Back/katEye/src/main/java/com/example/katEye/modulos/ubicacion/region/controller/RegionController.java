package com.example.katEye.modulos.ubicacion.region.controller;
import org.springframework.http.MediaType;

import com.example.katEye.modulos.ubicacion.comuna.dto.ComunaResponse;
import com.example.katEye.modulos.ubicacion.comuna.service.ComunaService;
import com.example.katEye.modulos.ubicacion.region.dto.RegionResponse;
import com.example.katEye.modulos.ubicacion.region.service.RegionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Ubicación", description = "Regiones y comunas")
@RestController
@RequestMapping(value = "/api/v1/regiones", produces = MediaType.APPLICATION_JSON_VALUE)
public class RegionController {

    private final RegionService regionService;
    private final ComunaService comunaService;

    public RegionController(RegionService regionService, ComunaService comunaService) {
        this.regionService = regionService;
        this.comunaService = comunaService;
    }

    @Operation(summary = "Lista regiones", description = "Devuelve todas las regiones disponibles. Operación pública.")
    @ApiResponses(@ApiResponse(responseCode = "200", description = "Regiones encontradas"))
    @GetMapping
    public List<RegionResponse> listar() {
        return regionService.listar();
    }

    @Operation(summary = "Obtiene una región", description = "Devuelve una región por su código. Operación pública.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Región encontrada"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @GetMapping("/{codigo}")
    public RegionResponse obtener(
            @Parameter(description = "Código de la región") @PathVariable String codigo) {
        return regionService.obtener(codigo);
    }

    @Operation(summary = "Lista comunas de una región", description = "Devuelve las comunas asociadas a la región. Operación pública.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Comunas encontradas"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @GetMapping("/{codigo}/comunas")
    public List<ComunaResponse> listarComunas(
            @Parameter(description = "Código de la región") @PathVariable String codigo) {
        return comunaService.listar(codigo);
    }
}

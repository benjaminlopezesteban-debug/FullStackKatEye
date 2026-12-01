package com.example.katEye.modulos.ubicacion.comuna.controller;
import org.springframework.http.MediaType;

import com.example.katEye.modulos.ubicacion.comuna.dto.ComunaResponse;
import com.example.katEye.modulos.ubicacion.comuna.service.ComunaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Ubicación", description = "Regiones y comunas")
@RestController
@RequestMapping(value = "/api/v1/comunas", produces = MediaType.APPLICATION_JSON_VALUE)
public class ComunaController {

    private final ComunaService comunaService;

    public ComunaController(ComunaService comunaService) {
        this.comunaService = comunaService;
    }

    @Operation(summary = "Lista comunas", description = "Devuelve las comunas, con filtro opcional por región. Operación pública.")
    @ApiResponses(@ApiResponse(responseCode = "200", description = "Comunas encontradas"))
    @GetMapping
    public List<ComunaResponse> listar(
            @Parameter(description = "Código de la región") @RequestParam(required = false) String regionCodigo) {
        return comunaService.listar(regionCodigo);
    }

    @Operation(summary = "Obtiene una comuna", description = "Devuelve una comuna por su código. Operación pública.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Comuna encontrada"),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/Error404")
    })
    @GetMapping("/{codigo}")
    public ComunaResponse obtener(
            @Parameter(description = "Código de la comuna") @PathVariable String codigo) {
        return comunaService.obtener(codigo);
    }
}

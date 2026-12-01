package com.example.katEye.shared.openapi;

import com.example.katEye.shared.exception.ErrorResponse;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "KatEye API",
                version = "1.0.0",
                description = """
                        API REST de TiendaKatEye. Documenta las operaciones CRUD y la lógica de negocio
                        de catálogo, contenido, ubicación, usuarios, carrito, checkout, pagos, pedidos
                        y facturación. Las rutas se exponen bajo /api/v1 y usan JWT Bearer salvo las
                        operaciones públicas indicadas en cada endpoint.""",
                contact = @Contact(name = "Equipo KatEye", email = "soporte@kateye.cl")),
        servers = {
            @Server(url = "/", description = "Mismo origen (Nginx o backend directo)"),
            @Server(url = "http://localhost:8080", description = "Backend en desarrollo")
        },
        tags = {
            @Tag(name = "Catálogo", description = "Productos, categorías, ofertas, imágenes y movimientos de stock"),
            @Tag(name = "Contenido", description = "Blog y mensajes de contacto"),
            @Tag(name = "Ubicación", description = "Regiones y comunas"),
            @Tag(name = "Usuarios", description = "Autenticación, usuarios, roles, intentos de acceso y recuperación"),
            @Tag(name = "Carrito", description = "Carrito de compras y validación de ítems"),
            @Tag(name = "Checkout", description = "Orquestación de la compra"),
            @Tag(name = "Pagos", description = "Simulación y reintento de pagos"),
            @Tag(name = "Pedidos", description = "Pedidos, estados y seguimiento"),
            @Tag(name = "Facturación", description = "Boletas y ventas")
        })
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Token JWT obtenido en POST /api/v1/auth/login o /api/v1/auth/registro")
public class OpenApiConfig {

    @Bean
    public OpenApiCustomizer respuestasComunes() {
        return openApi -> {
            if (openApi.getComponents() == null) {
                openApi.setComponents(new Components());
            }
            Components components = openApi.getComponents();
            Map<String, Schema> esquemas = ModelConverters.getInstance().readAll(ErrorResponse.class);
            if (esquemas.containsKey("ErrorResponse")) {
                components.addSchemas("ErrorResponse", esquemas.get("ErrorResponse"));
            }
            components.addResponses("Error400", respuesta("Solicitud inválida o datos de entrada no válidos"));
            components.addResponses("Error401", respuesta("No autenticado o token inválido"));
            components.addResponses("Error403", respuesta("Autenticado sin permisos suficientes"));
            components.addResponses("Error404", respuesta("Recurso no encontrado"));
            components.addResponses("Error409", respuesta("Conflicto con el estado actual o restricción de datos"));
            components.addResponses("Error422", respuesta("Regla de negocio incumplida"));
            components.addResponses("Error500", respuesta("Error interno del servidor"));
            if (openApi.getTags() != null) {
                Map<String, io.swagger.v3.oas.models.tags.Tag> unicos = new LinkedHashMap<>();
                for (io.swagger.v3.oas.models.tags.Tag tag : openApi.getTags()) {
                    io.swagger.v3.oas.models.tags.Tag existente = unicos.get(tag.getName());
                    if (existente == null || longitud(tag.getDescription()) > longitud(existente.getDescription())) {
                        unicos.put(tag.getName(), tag);
                    }
                }
                openApi.setTags(new ArrayList<>(unicos.values()));
            }
        };
    }

    private int longitud(String texto) {
        return texto == null ? 0 : texto.length();
    }

    private ApiResponse respuesta(String descripcion) {
        return new ApiResponse()
                .description(descripcion)
                .content(new Content().addMediaType(
                        org.springframework.http.MediaType.APPLICATION_JSON_VALUE,
                        new MediaType().schema(new Schema<>().$ref("#/components/schemas/ErrorResponse"))));
    }
}

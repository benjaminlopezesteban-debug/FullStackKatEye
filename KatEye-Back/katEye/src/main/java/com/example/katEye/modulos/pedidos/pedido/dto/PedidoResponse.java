package com.example.katEye.modulos.pedidos.pedido.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Pedido con su estado, totales y datos de contacto")
public record PedidoResponse(
        Long id,
        String numero,
        java.time.Instant creadoEn,
        Long usuarioId,
        String tipoEntrega,
        String contactoNombre,
        String contactoCorreo,
        String contactoTelefono,
        String direccion,
        String regionCodigo,
        String comunaCodigo,
        String metodoPago,
        String estado,
        BigDecimal subtotal,
        BigDecimal ahorro,
        BigDecimal costoDespacho,
        BigDecimal total,
        String transportista,
        String codigoSeguimiento,
        java.time.Instant expiraEn,
        List<PedidoProductoResponse> items) {
}

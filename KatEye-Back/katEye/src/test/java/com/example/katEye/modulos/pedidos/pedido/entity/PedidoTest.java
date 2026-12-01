package com.example.katEye.modulos.pedidos.pedido.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class PedidoTest {

    @Test
    void constructorRegistraFechaDeCreacion() {
        Instant antes = Instant.now().minusSeconds(1);

        Pedido pedido = new Pedido(
                "20261130-0001",
                1L,
                TipoEntrega.RETIRO,
                "Ana Pérez",
                "ana@example.com",
                "912345678",
                null,
                null,
                null,
                MetodoPago.TARJETA,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                "idempotencia-test",
                Instant.now().plusSeconds(1800));

        assertNotNull(pedido.getCreadoEn());
        assertFalse(pedido.getCreadoEn().isBefore(antes));
        assertEquals("20261130-0001", pedido.getNumero());
        assertEquals(EstadoPedido.PENDIENTE_PAGO, pedido.getEstado());
    }
}

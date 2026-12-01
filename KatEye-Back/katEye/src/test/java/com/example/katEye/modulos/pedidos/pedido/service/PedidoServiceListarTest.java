package com.example.katEye.modulos.pedidos.pedido.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.katEye.modulos.catalogo.movimientostock.service.MovimientoStockService;
import com.example.katEye.modulos.pedidos.historial.service.HistorialEstadoService;
import com.example.katEye.modulos.pedidos.pedido.dto.PedidoResponse;
import com.example.katEye.modulos.pedidos.pedido.entity.MetodoPago;
import com.example.katEye.modulos.pedidos.pedido.entity.Pedido;
import com.example.katEye.modulos.pedidos.pedido.entity.TipoEntrega;
import com.example.katEye.modulos.pedidos.pedido.repository.PedidoRepository;
import com.example.katEye.modulos.pedidos.pedidoproducto.repository.PedidoProductoRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class PedidoServiceListarTest {

    @Test
    void listarExponeCreadoEnYUsaElOrdenPorFecha() {
        PedidoRepository pedidoRepository = mock(PedidoRepository.class);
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

        when(pedidoRepository.findAllByOrderByCreadoEnDescIdDesc())
                .thenReturn(List.of(pedido));

        PedidoService service = new PedidoService(
                pedidoRepository,
                mock(PedidoProductoRepository.class),
                mock(HistorialEstadoService.class),
                mock(MovimientoStockService.class),
                30,
                "America/Santiago");

        List<PedidoResponse> respuesta = service.listar();

        assertEquals(1, respuesta.size());
        assertEquals(pedido.getNumero(), respuesta.get(0).numero());
        assertEquals(pedido.getCreadoEn(), respuesta.get(0).creadoEn());
        verify(pedidoRepository).findAllByOrderByCreadoEnDescIdDesc();
    }
}

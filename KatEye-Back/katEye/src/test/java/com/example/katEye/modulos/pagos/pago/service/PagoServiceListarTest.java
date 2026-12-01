package com.example.katEye.modulos.pagos.pago.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.katEye.modulos.catalogo.movimientostock.service.MovimientoStockService;
import com.example.katEye.modulos.pagos.pago.dto.PagoResponse;
import com.example.katEye.modulos.pagos.pago.entity.EstadoPago;
import com.example.katEye.modulos.pagos.pago.entity.TransaccionPago;
import com.example.katEye.modulos.pagos.pago.repository.PagoRepository;
import com.example.katEye.modulos.pedidos.pedido.dto.PedidoPagoResponse;
import com.example.katEye.modulos.pedidos.pedido.service.PedidoService;
import com.example.katEye.shared.idempotency.IdempotenciaService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

class PagoServiceListarTest {

    @Test
    void listarExponeFechaYUsaElOrdenPorFecha() {
        PagoRepository pagoRepository = mock(PagoRepository.class);
        PedidoService pedidoService = mock(PedidoService.class);
        TransaccionPago pago = new TransaccionPago(
                10L,
                "SIMULADO",
                "SIM-1",
                BigDecimal.valueOf(19990),
                EstadoPago.APROBADA,
                "00",
                null,
                "idempotencia-test");

        when(pagoRepository.findAllByOrderByFechaDescIdDesc())
                .thenReturn(List.of(pago));
        when(pedidoService.obtenerParaPago(10L))
                .thenReturn(new PedidoPagoResponse(
                        10L,
                        "20261130-0001",
                        "PAGADO",
                        "TARJETA",
                        BigDecimal.valueOf(19990),
                        1L,
                        "ana@example.com",
                        List.of()));

        PagoService service = new PagoService(
                pagoRepository,
                pedidoService,
                mock(MovimientoStockService.class),
                mock(IdempotenciaService.class),
                mock(ApplicationEventPublisher.class),
                "APROBADA");

        List<PagoResponse> respuesta = service.listar();

        assertEquals(1, respuesta.size());
        assertEquals(pago.getFecha(), respuesta.get(0).fecha());
        assertEquals("20261130-0001", respuesta.get(0).numeroPedido());
        verify(pagoRepository).findAllByOrderByFechaDescIdDesc();
    }
}

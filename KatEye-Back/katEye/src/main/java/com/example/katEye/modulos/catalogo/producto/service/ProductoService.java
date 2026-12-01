package com.example.katEye.modulos.catalogo.producto.service;

import com.example.katEye.modulos.catalogo.categoria.entity.Categoria;
import com.example.katEye.modulos.catalogo.categoria.service.CategoriaService;
import com.example.katEye.modulos.catalogo.movimientostock.entity.TipoMovimiento;
import com.example.katEye.modulos.catalogo.movimientostock.service.MovimientoStockService;
import com.example.katEye.modulos.catalogo.oferta.entity.Oferta;
import com.example.katEye.modulos.catalogo.oferta.repository.OfertaRepository;
import com.example.katEye.modulos.catalogo.producto.dto.ProductoRequest;
import com.example.katEye.modulos.catalogo.producto.dto.ProductoResponse;
import com.example.katEye.modulos.catalogo.producto.dto.StockUpdateRequest;
import com.example.katEye.modulos.catalogo.producto.entity.Producto;
import com.example.katEye.modulos.catalogo.producto.exception.CodigoProductoDuplicadoException;
import com.example.katEye.modulos.catalogo.producto.exception.ProductoNoEncontradoException;
import com.example.katEye.modulos.catalogo.producto.exception.StockInsuficienteException;
import com.example.katEye.modulos.catalogo.producto.repository.ProductoRepository;
import com.example.katEye.modulos.catalogo.productoimagen.entity.ProductoImagen;
import com.example.katEye.modulos.catalogo.productoimagen.repository.ProductoImagenRepository;
import com.example.katEye.shared.security.SecurityUtils;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaService categoriaService;
    private final OfertaRepository ofertaRepository;
    private final MovimientoStockService movimientoStockService;
    private final ProductoImagenRepository productoImagenRepository;

    public ProductoService(
            ProductoRepository productoRepository,
            CategoriaService categoriaService,
            OfertaRepository ofertaRepository,
            MovimientoStockService movimientoStockService,
            ProductoImagenRepository productoImagenRepository) {
        this.productoRepository = productoRepository;
        this.categoriaService = categoriaService;
        this.ofertaRepository = ofertaRepository;
        this.movimientoStockService = movimientoStockService;
        this.productoImagenRepository = productoImagenRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(Long categoriaId, BigDecimal precioMin, BigDecimal precioMax) {
        return aResponses(productoRepository.buscar(categoriaId, precioMin, precioMax));
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) {
        return aResponses(List.of(obtenerEntidad(id))).get(0);
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> relacionados(Long id) {
        Producto producto = obtenerEntidad(id);
        return aResponses(productoRepository
                .findTop8ByCategoriaIdAndIdNotAndActivoTrueOrderByNombreAsc(
                        producto.getCategoria().getId(), id));
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> stockCritico() {
        return aResponses(productoRepository.listarStockCritico());
    }

    @Transactional(readOnly = true)
    public Producto obtenerEntidad(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ProductoNoEncontradoException(id));
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest request) {
        String codigo = normalizarCodigo(request.codigo());
        if (productoRepository.existsByCodigo(codigo)) {
            throw new CodigoProductoDuplicadoException(codigo);
        }
        Categoria categoria = categoriaService.obtenerEntidad(request.categoriaId());
        Producto producto = new Producto(
                codigo,
                request.nombre().trim(),
                request.descripcion(),
                request.precio(),
                request.stock(),
                request.stockCritico(),
                categoria,
                request.activo() == null || request.activo());
        return aResponses(List.of(productoRepository.save(producto))).get(0);
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        Producto producto = obtenerEntidad(id);
        String codigo = normalizarCodigo(request.codigo());
        if (productoRepository.existsByCodigoAndIdNot(codigo, id)) {
            throw new CodigoProductoDuplicadoException(codigo);
        }
        Categoria categoria = categoriaService.obtenerEntidad(request.categoriaId());
        producto.actualizar(
                codigo,
                request.nombre().trim(),
                request.descripcion(),
                request.precio(),
                request.stockCritico(),
                categoria,
                request.activo() == null || request.activo());
        sincronizarStock(producto, request.stock(), "Actualizacion de producto");
        return aResponses(List.of(producto)).get(0);
    }

    @Transactional
    public void eliminar(Long id) {
        obtenerEntidad(id).desactivar();
    }

    @Transactional
    public ProductoResponse actualizarStock(Long id, StockUpdateRequest request) {
        Producto producto = obtenerEntidad(id);
        sincronizarStock(producto, request.stock(), request.motivo());
        return aResponses(List.of(producto)).get(0);
    }

    private void sincronizarStock(Producto producto, Integer nuevoStock, String motivo) {
        int stockAnterior = producto.getStock();
        producto.cambiarStock(nuevoStock);
        int diferencia = nuevoStock - stockAnterior;
        if (diferencia != 0) {
            movimientoStockService.registrar(
                    producto,
                    TipoMovimiento.AJUSTE,
                    Math.abs(diferencia),
                    motivo,
                    null,
                    SecurityUtils.usuarioActualId().orElse(null));
        }
    }

    @Transactional(readOnly = true)
    public BigDecimal obtenerPrecioVigente(Long id) {
        Producto producto = obtenerEntidad(id);
        Instant ahora = Instant.now();
        return ofertaRepository
                .findFirstByProductoIdAndDesdeLessThanEqualAndHastaAfterOrderByDesdeDesc(id, ahora, ahora)
                .map(Oferta::getPrecioOferta)
                .orElse(producto.getPrecio());
    }

    @Transactional(readOnly = true)
    public void verificarDisponibilidad(Long id, int cantidad) {
        Producto producto = obtenerEntidad(id);
        if (!producto.isActivo() || producto.getStock() < cantidad) {
            throw new StockInsuficienteException(producto.getNombre(), producto.getStock());
        }
    }

    @Transactional
    public void descontarStock(Long id, int cantidad) {
        Producto producto = obtenerEntidad(id);
        if (producto.getStock() < cantidad) {
            throw new StockInsuficienteException(producto.getNombre(), producto.getStock());
        }
        producto.cambiarStock(producto.getStock() - cantidad);
    }

    private String normalizarCodigo(String codigo) {
        return codigo.trim().toUpperCase();
    }

    private List<ProductoResponse> aResponses(List<Producto> productos) {
        if (productos.isEmpty()) {
            return List.of();
        }
        Instant ahora = Instant.now();
        List<Long> ids = productos.stream().map(Producto::getId).toList();

        Map<Long, BigDecimal> ofertas = ofertaRepository.findVigentesPorProductos(ids, ahora).stream()
                .collect(Collectors.toMap(
                        oferta -> oferta.getProducto().getId(),
                        Oferta::getPrecioOferta,
                        (primera, segunda) -> primera,
                        LinkedHashMap::new));

        Map<Long, String> imagenes = productoImagenRepository
                .findByProductoIdInOrderByProductoIdAscOrdenAsc(ids).stream()
                .collect(Collectors.toMap(
                        imagen -> imagen.getProducto().getId(),
                        ProductoImagen::getUrl,
                        (primera, segunda) -> primera,
                        LinkedHashMap::new));

        return productos.stream()
                .map(producto -> aResponse(
                        producto,
                        ofertas.get(producto.getId()),
                        imagenes.get(producto.getId())))
                .toList();
    }

    private ProductoResponse aResponse(Producto producto, BigDecimal precioOferta, String imagenUrl) {
        BigDecimal precioFinal = precioOferta != null ? precioOferta : producto.getPrecio();

        return new ProductoResponse(
                producto.getId(),
                producto.getCodigo(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio(),
                precioOferta,
                precioFinal,
                producto.getStock(),
                producto.getStockCritico(),
                producto.getCategoria().getId(),
                producto.getCategoria().getNombre(),
                imagenUrl,
                producto.isActivo());
    }
}

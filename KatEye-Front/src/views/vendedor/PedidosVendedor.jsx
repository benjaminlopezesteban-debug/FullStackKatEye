import { useCallback, useMemo, useState } from "react";
import { listarPedidos } from "../../api/endpoints/pedidos";
import { useApi } from "../../hooks/useApi";
import { formatearPrecio } from "../../utils/formatearPrecio";

const FILTROS_INICIALES = {
  numero: "",
  fecha: "",
  usuario: "",
  correo: "",
};

const CLASES_ESTADO = {
  PENDIENTE_PAGO: "text-bg-warning",
  PAGO_RECHAZADO: "text-bg-danger",
  PAGADO: "text-bg-success",
  EN_PREPARACION: "text-bg-info",
  ENVIADO: "text-bg-primary",
  LISTO_PARA_RETIRO: "text-bg-info",
  ENTREGADO: "text-bg-success",
  EXPIRADO: "text-bg-secondary",
  CANCELADO: "text-bg-secondary",
  DEVUELTO: "text-bg-secondary",
};

function normalizarTexto(valor) {
  return String(valor ?? "")
    .trim()
    .toLowerCase();
}

export function fechaLocal(valor) {
  const fecha = new Date(valor);
  if (Number.isNaN(fecha.getTime())) return "";

  const anio = fecha.getFullYear();
  const mes = String(fecha.getMonth() + 1).padStart(2, "0");
  const dia = String(fecha.getDate()).padStart(2, "0");
  return `${anio}-${mes}-${dia}`;
}

function formatearFecha(valor) {
  const fecha = new Date(valor);
  if (Number.isNaN(fecha.getTime())) return "—";

  return new Intl.DateTimeFormat("es-CL", {
    dateStyle: "short",
    timeStyle: "short",
  }).format(fecha);
}

function etiquetaEstado(estado) {
  return String(estado ?? "").replaceAll("_", " ");
}

function PedidosVendedor() {
  const [filtros, setFiltros] = useState(FILTROS_INICIALES);
  const cargarPedidos = useCallback(() => listarPedidos(), []);
  const { data: pedidos, loading, error } = useApi(cargarPedidos);

  const pedidosFiltrados = useMemo(() => {
    const numero = normalizarTexto(filtros.numero);
    const usuario = normalizarTexto(filtros.usuario);
    const correo = normalizarTexto(filtros.correo);

    return (pedidos ?? []).filter((pedido) => {
      const coincideNumero =
        !numero || normalizarTexto(pedido.numero).includes(numero);
      const coincideFecha =
        !filtros.fecha || fechaLocal(pedido.creadoEn) === filtros.fecha;
      const coincideUsuario =
        !usuario ||
        normalizarTexto(pedido.contactoNombre).includes(usuario) ||
        normalizarTexto(pedido.usuarioId).includes(usuario);
      const coincideCorreo =
        !correo || normalizarTexto(pedido.contactoCorreo).includes(correo);

      return (
        coincideNumero && coincideFecha && coincideUsuario && coincideCorreo
      );
    });
  }, [pedidos, filtros]);

  function actualizarFiltro(campo, valor) {
    setFiltros((previos) => ({ ...previos, [campo]: valor }));
  }

  function limpiarFiltros() {
    setFiltros(FILTROS_INICIALES);
  }

  return (
    <div>
      <div className="d-flex flex-wrap justify-content-between align-items-end gap-3 mb-4">
        <div>
          <h2 className="h3 mb-1">Pedidos</h2>
          <p className="text-muted mb-0">
            Pedidos de la tienda ordenados por fecha de creación.
          </p>
        </div>
        <span className="badge text-bg-light">
          {pedidosFiltrados.length} de {pedidos?.length ?? 0}
        </span>
      </div>

      <div className="panel-filtros-pedidos mb-4">
        <div className="row g-3">
          <div className="col-12 col-md-6 col-lg-3">
            <label htmlFor="filtro-numero" className="form-label">
              Número
            </label>
            <input
              id="filtro-numero"
              type="search"
              className="form-control"
              placeholder="Buscar número"
              value={filtros.numero}
              onChange={(evento) =>
                actualizarFiltro("numero", evento.target.value)
              }
            />
          </div>

          <div className="col-12 col-md-6 col-lg-3">
            <label htmlFor="filtro-fecha" className="form-label">
              Fecha
            </label>
            <input
              id="filtro-fecha"
              type="date"
              className="form-control"
              value={filtros.fecha}
              onChange={(evento) =>
                actualizarFiltro("fecha", evento.target.value)
              }
            />
          </div>

          <div className="col-12 col-md-6 col-lg-3">
            <label htmlFor="filtro-usuario" className="form-label">
              Usuario
            </label>
            <input
              id="filtro-usuario"
              type="search"
              className="form-control"
              placeholder="Nombre o ID"
              value={filtros.usuario}
              onChange={(evento) =>
                actualizarFiltro("usuario", evento.target.value)
              }
            />
          </div>

          <div className="col-12 col-md-6 col-lg-3">
            <label htmlFor="filtro-correo" className="form-label">
              Correo
            </label>
            <input
              id="filtro-correo"
              type="search"
              className="form-control"
              placeholder="Buscar correo"
              value={filtros.correo}
              onChange={(evento) =>
                actualizarFiltro("correo", evento.target.value)
              }
            />
          </div>

          <div className="col-12 text-end">
            <button
              type="button"
              className="btn btn-outline-secondary"
              onClick={limpiarFiltros}
            >
              Limpiar filtros
            </button>
          </div>
        </div>
      </div>

      {loading && (
        <div className="alert alert-info" role="status">
          Cargando pedidos...
        </div>
      )}

      {error && (
        <div className="alert alert-danger" role="alert">
          No se pudieron cargar los pedidos: {error.mensaje}
        </div>
      )}

      {!loading && !error && pedidosFiltrados.length === 0 && (
        <div className="alert alert-info">
          No hay pedidos que coincidan con los filtros.
        </div>
      )}

      {!loading && !error && pedidosFiltrados.length > 0 && (
        <div className="table-responsive panel-tabla">
          <table className="table table-hover align-middle mb-0">
            <thead>
              <tr>
                <th scope="col">Número</th>
                <th scope="col">Fecha</th>
                <th scope="col">Usuario</th>
                <th scope="col">Cliente</th>
                <th scope="col">Correo</th>
                <th scope="col">Estado</th>
                <th scope="col" className="text-end">
                  Total
                </th>
              </tr>
            </thead>
            <tbody>
              {pedidosFiltrados.map((pedido) => (
                <tr key={pedido.id ?? pedido.numero}>
                  <td className="fw-semibold">{pedido.numero}</td>
                  <td>{formatearFecha(pedido.creadoEn)}</td>
                  <td>
                    {pedido.usuarioId ? `#${pedido.usuarioId}` : "Invitado"}
                  </td>
                  <td>{pedido.contactoNombre}</td>
                  <td>{pedido.contactoCorreo}</td>
                  <td>
                    <span
                      className={`badge ${
                        CLASES_ESTADO[pedido.estado] ?? "text-bg-secondary"
                      }`}
                    >
                      {etiquetaEstado(pedido.estado)}
                    </span>
                  </td>
                  <td className="text-end">{formatearPrecio(pedido.total)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}

export default PedidosVendedor;

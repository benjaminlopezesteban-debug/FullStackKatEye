import { useCallback, useMemo, useState } from "react";
import { listarPagosAdmin } from "../../api/endpoints/pagos";
import { useApi } from "../../hooks/useApi";
import { formatearPrecio } from "../../utils/formatearPrecio";

const CLASES_ESTADO = {
  APROBADA: "text-bg-success",
  RECHAZADA: "text-bg-danger",
  INICIADA: "text-bg-warning",
  PENDIENTE: "text-bg-warning",
  ANULADA: "text-bg-secondary",
};

function fechaLocal(valor) {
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

function AdminPagos() {
  const [fecha, setFecha] = useState("");
  const cargarPagos = useCallback(() => listarPagosAdmin(), []);
  const { data: pagos, loading, error } = useApi(cargarPagos);

  const pagosFiltrados = useMemo(() => {
    if (!fecha) return pagos ?? [];
    return (pagos ?? []).filter((pago) => fechaLocal(pago.fecha) === fecha);
  }, [pagos, fecha]);

  return (
    <div>
      <div className="d-flex flex-wrap justify-content-between align-items-end gap-3 mb-4">
        <div>
          <h2 className="h3 mb-1">Pagos</h2>
          <p className="text-muted mb-0">
            Transacciones registradas, ordenadas por fecha descendente.
          </p>
        </div>
        <span className="badge text-bg-light">
          {pagosFiltrados.length} de {pagos?.length ?? 0}
        </span>
      </div>

      <div className="panel-filtros-pedidos mb-4">
        <div className="row g-3 align-items-end">
          <div className="col-12 col-md-5">
            <label htmlFor="filtro-fecha-pago" className="form-label">
              Fecha
            </label>
            <input
              id="filtro-fecha-pago"
              type="date"
              className="form-control"
              value={fecha}
              onChange={(evento) => setFecha(evento.target.value)}
            />
          </div>
          <div className="col-12 col-md-7 text-end">
            <button
              type="button"
              className="btn btn-outline-secondary"
              onClick={() => setFecha("")}
            >
              Limpiar filtro
            </button>
          </div>
        </div>
      </div>

      {loading && (
        <div className="alert alert-info" role="status">
          Cargando pagos...
        </div>
      )}

      {error && (
        <div className="alert alert-danger" role="alert">
          No se pudieron cargar los pagos: {error.mensaje}
        </div>
      )}

      {!loading && !error && pagosFiltrados.length === 0 && (
        <div className="alert alert-info">
          No hay pagos que coincidan con el filtro.
        </div>
      )}

      {!loading && !error && pagosFiltrados.length > 0 && (
        <div className="table-responsive panel-tabla">
          <table className="table table-hover align-middle mb-0">
            <thead>
              <tr>
                <th scope="col">ID</th>
                <th scope="col">Pedido</th>
                <th scope="col">Fecha</th>
                <th scope="col" className="text-end">
                  Monto
                </th>
                <th scope="col">Estado</th>
                <th scope="col">Código</th>
                <th scope="col">Referencia</th>
              </tr>
            </thead>
            <tbody>
              {pagosFiltrados.map((pago) => (
                <tr key={pago.id}>
                  <td>{pago.id}</td>
                  <td className="fw-semibold">{pago.numeroPedido}</td>
                  <td>{formatearFecha(pago.fecha)}</td>
                  <td className="text-end">{formatearPrecio(pago.monto)}</td>
                  <td>
                    <span
                      className={`badge ${
                        CLASES_ESTADO[pago.estado] ?? "text-bg-secondary"
                      }`}
                    >
                      {pago.estado}
                    </span>
                  </td>
                  <td>{pago.codigoRespuesta ?? "—"}</td>
                  <td className="small text-muted">{pago.referenciaExterna}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}

export default AdminPagos;

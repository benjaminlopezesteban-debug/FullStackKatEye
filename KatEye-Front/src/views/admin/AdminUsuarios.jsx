import { useCallback, useMemo, useState } from "react";
import {
  asignarRolUsuario,
  eliminarUsuario,
  listarRoles,
  listarUsuarios,
} from "../../api/endpoints/usuarios";
import { useSesion } from "../../context/SesionContext";
import { useApi } from "../../hooks/useApi";
import { normalizarRol, ROL_ADMINISTRADOR } from "../../utils/roles";

const FILTROS_INICIALES = { texto: "", rol: "" };

function AdminUsuarios() {
  const { usuario: usuarioActual } = useSesion();
  const [filtros, setFiltros] = useState(FILTROS_INICIALES);
  const [actualizandoId, setActualizandoId] = useState(null);
  const [errorAccion, setErrorAccion] = useState(null);
  const [mensaje, setMensaje] = useState("");

  const cargarUsuarios = useCallback(() => listarUsuarios(), []);
  const cargarRoles = useCallback(() => listarRoles(), []);
  const {
    data: usuarios,
    loading,
    error,
    refetch: recargarUsuarios,
  } = useApi(cargarUsuarios);
  const { data: roles } = useApi(cargarRoles);

  const rolIdPorNombre = useMemo(() => {
    return (roles ?? []).reduce((mapa, rol) => {
      mapa[normalizarRol(rol.nombre)] = String(rol.id);
      return mapa;
    }, {});
  }, [roles]);

  const totalAdminsActivos = useMemo(() => {
    return (usuarios ?? []).filter(
      (usuario) =>
        usuario.activo && normalizarRol(usuario.rol) === ROL_ADMINISTRADOR,
    ).length;
  }, [usuarios]);

  const usuariosFiltrados = useMemo(() => {
    const texto = filtros.texto.trim().toLowerCase();
    const rol = normalizarRol(filtros.rol);

    return (usuarios ?? []).filter((usuario) => {
      const coincideTexto =
        !texto ||
        String(usuario.id).includes(texto) ||
        String(usuario.nombre ?? "")
          .toLowerCase()
          .includes(texto) ||
        String(usuario.correo ?? "")
          .toLowerCase()
          .includes(texto);
      const coincideRol = !rol || normalizarRol(usuario.rol) === rol;
      return coincideTexto && coincideRol;
    });
  }, [usuarios, filtros]);

  function esPropio(usuario) {
    return usuario.id === usuarioActual?.id;
  }

  function esUltimoAdminActivo(usuario) {
    return (
      usuario.activo &&
      normalizarRol(usuario.rol) === ROL_ADMINISTRADOR &&
      totalAdminsActivos <= 1
    );
  }

  function gestionBloqueada(usuario) {
    return esPropio(usuario) || !usuario.activo || esUltimoAdminActivo(usuario);
  }

  function actualizarFiltro(campo, valor) {
    setFiltros((previos) => ({ ...previos, [campo]: valor }));
  }

  function limpiarFiltros() {
    setFiltros(FILTROS_INICIALES);
  }

  async function cambiarRol(usuario, rolId) {
    if (!rolId) return;

    setActualizandoId(usuario.id);
    setErrorAccion(null);
    setMensaje("");
    try {
      await asignarRolUsuario(usuario.id, Number(rolId));
      setMensaje(`Rol de ${usuario.nombre} actualizado correctamente.`);
      recargarUsuarios();
    } catch (fallo) {
      setErrorAccion(fallo);
    } finally {
      setActualizandoId(null);
    }
  }

  async function borrar(usuario) {
    if (!window.confirm(`¿Desactivar la cuenta de “${usuario.nombre}”?`)) {
      return;
    }

    setErrorAccion(null);
    setMensaje("");
    try {
      await eliminarUsuario(usuario.id);
      setMensaje(`Usuario ${usuario.nombre} desactivado correctamente.`);
      recargarUsuarios();
    } catch (fallo) {
      setErrorAccion(fallo);
    }
  }

  return (
    <div>
      <div className="d-flex flex-wrap justify-content-between align-items-end gap-3 mb-4">
        <div>
          <h2 className="h3 mb-1">Usuarios</h2>
          <p className="text-muted mb-0">
            Promueve usuarios registrados a Vendedor o Administrador.
          </p>
        </div>
        <span className="badge text-bg-light">
          {usuariosFiltrados.length} de {usuarios?.length ?? 0}
        </span>
      </div>

      {mensaje && (
        <div className="alert alert-success" role="status">
          {mensaje}
        </div>
      )}

      {errorAccion && (
        <div className="alert alert-danger" role="alert">
          {errorAccion.mensaje ?? "No se pudo completar la operación."}
        </div>
      )}

      <div className="panel-filtros-pedidos mb-4">
        <div className="row g-3 align-items-end">
          <div className="col-12 col-md-6">
            <label htmlFor="filtro-usuario-texto" className="form-label">
              Buscar
            </label>
            <input
              id="filtro-usuario-texto"
              type="search"
              className="form-control"
              placeholder="ID, nombre o correo"
              value={filtros.texto}
              onChange={(evento) =>
                actualizarFiltro("texto", evento.target.value)
              }
            />
          </div>

          <div className="col-12 col-md-4">
            <label htmlFor="filtro-usuario-rol" className="form-label">
              Rol
            </label>
            <select
              id="filtro-usuario-rol"
              className="form-select"
              value={filtros.rol}
              onChange={(evento) =>
                actualizarFiltro("rol", evento.target.value)
              }
            >
              <option value="">Todos los roles</option>
              {roles?.map((rol) => (
                <option key={rol.id} value={rol.nombre}>
                  {rol.nombre}
                </option>
              ))}
            </select>
          </div>

          <div className="col-12 col-md-2 text-end">
            <button
              type="button"
              className="btn btn-outline-secondary"
              onClick={limpiarFiltros}
            >
              Limpiar
            </button>
          </div>
        </div>
      </div>

      {loading && (
        <div className="alert alert-info" role="status">
          Cargando usuarios...
        </div>
      )}

      {error && (
        <div className="alert alert-danger" role="alert">
          No se pudieron cargar los usuarios: {error.mensaje}
        </div>
      )}

      {!loading && !error && usuariosFiltrados.length === 0 && (
        <div className="alert alert-info">
          No hay usuarios que coincidan con los filtros.
        </div>
      )}

      {!loading && !error && usuariosFiltrados.length > 0 && (
        <div className="table-responsive panel-tabla">
          <table className="table table-hover align-middle mb-0">
            <thead>
              <tr>
                <th scope="col">ID</th>
                <th scope="col">Nombre</th>
                <th scope="col">Correo</th>
                <th scope="col">Rol</th>
                <th scope="col">Estado</th>
                <th scope="col" className="text-end">
                  Acciones
                </th>
              </tr>
            </thead>
            <tbody>
              {usuariosFiltrados.map((usuario) => {
                const bloqueado = gestionBloqueada(usuario);
                return (
                  <tr key={usuario.id}>
                    <td>{usuario.id}</td>
                    <td className="fw-semibold">{usuario.nombre}</td>
                    <td>{usuario.correo}</td>
                    <td>
                      <select
                        className="form-select form-select-sm"
                        aria-label={`Rol de ${usuario.nombre}`}
                        value={rolIdPorNombre[normalizarRol(usuario.rol)] ?? ""}
                        disabled={bloqueado || actualizandoId === usuario.id}
                        onChange={(evento) =>
                          cambiarRol(usuario, evento.target.value)
                        }
                      >
                        {roles?.map((rol) => (
                          <option key={rol.id} value={rol.id}>
                            {rol.nombre}
                          </option>
                        ))}
                      </select>
                    </td>
                    <td>
                      <span
                        className={`badge ${
                          usuario.activo
                            ? "text-bg-success"
                            : "text-bg-secondary"
                        }`}
                      >
                        {usuario.activo ? "Activo" : "Inactivo"}
                      </span>
                    </td>
                    <td className="text-end">
                      <button
                        type="button"
                        className="btn btn-sm btn-outline-danger"
                        aria-label={`Desactivar ${usuario.nombre}`}
                        disabled={bloqueado}
                        onClick={() => borrar(usuario)}
                      >
                        Desactivar
                      </button>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}

export default AdminUsuarios;

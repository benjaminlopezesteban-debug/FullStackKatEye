import { useCallback, useMemo, useState } from "react";
import {
  actualizarProducto,
  agregarImagenProducto,
  crearProducto,
  eliminarImagenProducto,
  eliminarProducto,
  listarImagenesProducto,
  listarProductos,
} from "../../api/endpoints/productos";
import { listarCategorias } from "../../api/endpoints/categorias";
import { useApi } from "../../hooks/useApi";
import { formatearPrecio } from "../../utils/formatearPrecio";

const FILTROS_INICIALES = { id: "", nombre: "" };

function formularioVacio() {
  return {
    id: null,
    codigo: "",
    nombre: "",
    descripcion: "",
    precio: "",
    stock: "",
    stockCritico: "",
    categoriaId: "",
    imagenUrl: "",
    imagenOriginal: "",
  };
}

function formularioDesdeProducto(producto) {
  return {
    id: producto.id,
    codigo: producto.codigo ?? "",
    nombre: producto.nombre ?? "",
    descripcion: producto.descripcion ?? "",
    precio: String(producto.precio ?? ""),
    stock: String(producto.stock ?? ""),
    stockCritico: String(producto.stockCritico ?? ""),
    categoriaId: String(producto.categoriaId ?? ""),
    imagenUrl: producto.imagenUrl ?? "",
    imagenOriginal: producto.imagenUrl ?? "",
  };
}

function AdminProductos() {
  const [filtros, setFiltros] = useState(FILTROS_INICIALES);
  const [formulario, setFormulario] = useState(null);
  const [guardando, setGuardando] = useState(false);
  const [errorAccion, setErrorAccion] = useState(null);
  const [mensaje, setMensaje] = useState("");

  const cargarProductos = useCallback(() => listarProductos(), []);
  const cargarCategorias = useCallback(() => listarCategorias(), []);
  const {
    data: productos,
    loading,
    error,
    refetch: recargarProductos,
  } = useApi(cargarProductos);
  const { data: categorias } = useApi(cargarCategorias);

  const productosFiltrados = useMemo(() => {
    const id = filtros.id.trim();
    const nombre = filtros.nombre.trim().toLowerCase();

    return (productos ?? []).filter((producto) => {
      const coincideId = !id || String(producto.id).includes(id);
      const coincideNombre =
        !nombre ||
        String(producto.nombre ?? "")
          .toLowerCase()
          .includes(nombre);
      return coincideId && coincideNombre;
    });
  }, [productos, filtros]);

  function actualizarFiltro(campo, valor) {
    setFiltros((previos) => ({ ...previos, [campo]: valor }));
  }

  function limpiarFiltros() {
    setFiltros(FILTROS_INICIALES);
  }

  function iniciarCreacion() {
    setFormulario(formularioVacio());
    setErrorAccion(null);
    setMensaje("");
  }

  function iniciarEdicion(producto) {
    setFormulario(formularioDesdeProducto(producto));
    setErrorAccion(null);
    setMensaje("");
  }

  function cancelarFormulario() {
    setFormulario(null);
    setErrorAccion(null);
  }

  function cambiarCampo(campo, valor) {
    setFormulario((previo) => ({ ...previo, [campo]: valor }));
  }

  async function reemplazarImagen(productoId, url) {
    const imagenes = await listarImagenesProducto(productoId);
    await Promise.all(
      imagenes.map((imagen) => eliminarImagenProducto(productoId, imagen.id)),
    );
    if (url.trim()) {
      await agregarImagenProducto(productoId, { url: url.trim(), orden: 0 });
    }
  }

  async function guardar(evento) {
    evento.preventDefault();
    setGuardando(true);
    setErrorAccion(null);
    setMensaje("");

    const datos = {
      codigo: formulario.codigo.trim(),
      nombre: formulario.nombre.trim(),
      descripcion: formulario.descripcion.trim(),
      precio: Number(formulario.precio),
      stock: Number(formulario.stock),
      stockCritico:
        formulario.stockCritico === "" ? null : Number(formulario.stockCritico),
      categoriaId: Number(formulario.categoriaId),
      activo: true,
    };

    try {
      let producto;
      if (formulario.id) {
        producto = await actualizarProducto(formulario.id, datos);
      } else {
        producto = await crearProducto(datos);
      }

      const nuevaImagen = formulario.imagenUrl.trim();
      if (formulario.id) {
        if (nuevaImagen !== formulario.imagenOriginal.trim()) {
          await reemplazarImagen(producto.id, nuevaImagen);
        }
      } else if (nuevaImagen) {
        await agregarImagenProducto(producto.id, {
          url: nuevaImagen,
          orden: 0,
        });
      }

      setMensaje(
        formulario.id
          ? "Producto actualizado correctamente."
          : "Producto creado correctamente.",
      );
      setFormulario(null);
      recargarProductos();
    } catch (fallo) {
      setErrorAccion(fallo);
    } finally {
      setGuardando(false);
    }
  }

  async function borrar(producto) {
    if (!window.confirm(`¿Eliminar el producto “${producto.nombre}”?`)) {
      return;
    }

    setErrorAccion(null);
    setMensaje("");
    try {
      await eliminarProducto(producto.id);
      setMensaje("Producto eliminado correctamente.");
      recargarProductos();
    } catch (fallo) {
      setErrorAccion(fallo);
    }
  }

  return (
    <div>
      <div className="d-flex flex-wrap justify-content-between align-items-end gap-3 mb-4">
        <div>
          <h2 className="h3 mb-1">Productos</h2>
          <p className="text-muted mb-0">
            Administra el catálogo, el stock y la imagen principal.
          </p>
        </div>
        <button
          type="button"
          className="btn btn-primary"
          onClick={iniciarCreacion}
        >
          Nuevo producto
        </button>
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

      {formulario && (
        <form className="card panel-formulario mb-4" onSubmit={guardar}>
          <div className="card-body">
            <h3 className="h5 mb-3">
              {formulario.id
                ? `Editar producto #${formulario.id}`
                : "Nuevo producto"}
            </h3>

            <div className="row g-3">
              <div className="col-12 col-md-3">
                <label htmlFor="producto-codigo" className="form-label">
                  Código
                </label>
                <input
                  id="producto-codigo"
                  className="form-control"
                  required
                  minLength="3"
                  maxLength="20"
                  value={formulario.codigo}
                  onChange={(evento) =>
                    cambiarCampo("codigo", evento.target.value)
                  }
                />
              </div>

              <div className="col-12 col-md-6">
                <label htmlFor="producto-nombre" className="form-label">
                  Nombre
                </label>
                <input
                  id="producto-nombre"
                  className="form-control"
                  required
                  maxLength="100"
                  value={formulario.nombre}
                  onChange={(evento) =>
                    cambiarCampo("nombre", evento.target.value)
                  }
                />
              </div>

              <div className="col-12 col-md-3">
                <label htmlFor="producto-categoria" className="form-label">
                  Categoría
                </label>
                <select
                  id="producto-categoria"
                  className="form-select"
                  required
                  value={formulario.categoriaId}
                  onChange={(evento) =>
                    cambiarCampo("categoriaId", evento.target.value)
                  }
                >
                  <option value="">Selecciona una categoría</option>
                  {categorias?.map((categoria) => (
                    <option key={categoria.id} value={categoria.id}>
                      {categoria.nombre}
                    </option>
                  ))}
                </select>
              </div>

              <div className="col-12">
                <label htmlFor="producto-descripcion" className="form-label">
                  Descripción
                </label>
                <textarea
                  id="producto-descripcion"
                  className="form-control"
                  rows="2"
                  maxLength="500"
                  value={formulario.descripcion}
                  onChange={(evento) =>
                    cambiarCampo("descripcion", evento.target.value)
                  }
                />
              </div>

              <div className="col-6 col-md-3">
                <label htmlFor="producto-precio" className="form-label">
                  Precio
                </label>
                <input
                  id="producto-precio"
                  type="number"
                  className="form-control"
                  required
                  min="0"
                  step="1"
                  value={formulario.precio}
                  onChange={(evento) =>
                    cambiarCampo("precio", evento.target.value)
                  }
                />
              </div>

              <div className="col-6 col-md-2">
                <label htmlFor="producto-stock" className="form-label">
                  Stock
                </label>
                <input
                  id="producto-stock"
                  type="number"
                  className="form-control"
                  required
                  min="0"
                  step="1"
                  value={formulario.stock}
                  onChange={(evento) =>
                    cambiarCampo("stock", evento.target.value)
                  }
                />
              </div>

              <div className="col-6 col-md-2">
                <label htmlFor="producto-stock-critico" className="form-label">
                  Stock crítico
                </label>
                <input
                  id="producto-stock-critico"
                  type="number"
                  className="form-control"
                  min="0"
                  step="1"
                  value={formulario.stockCritico}
                  onChange={(evento) =>
                    cambiarCampo("stockCritico", evento.target.value)
                  }
                />
              </div>

              <div className="col-12 col-md-5">
                <label htmlFor="producto-imagen" className="form-label">
                  Imagen URL
                </label>
                <input
                  id="producto-imagen"
                  type="url"
                  className="form-control"
                  placeholder="https://..."
                  value={formulario.imagenUrl}
                  onChange={(evento) =>
                    cambiarCampo("imagenUrl", evento.target.value)
                  }
                />
              </div>

              <div className="col-12">
                <span className="form-label d-block">Vista previa</span>
                {formulario.imagenUrl ? (
                  <img
                    src={formulario.imagenUrl}
                    alt="Vista previa del producto"
                    className="panel-imagen-preview"
                  />
                ) : (
                  <p className="text-muted small mb-0">Sin imagen.</p>
                )}
              </div>
            </div>

            <div className="d-flex justify-content-end gap-2 mt-3">
              <button
                type="button"
                className="btn btn-outline-secondary"
                onClick={cancelarFormulario}
                disabled={guardando}
              >
                Cancelar
              </button>
              <button
                type="submit"
                className="btn btn-primary"
                disabled={guardando}
              >
                {guardando ? "Guardando..." : "Guardar"}
              </button>
            </div>
          </div>
        </form>
      )}

      <div className="panel-filtros-pedidos mb-4">
        <div className="row g-3 align-items-end">
          <div className="col-12 col-md-4">
            <label htmlFor="filtro-id-producto" className="form-label">
              ID
            </label>
            <input
              id="filtro-id-producto"
              type="search"
              className="form-control"
              placeholder="Buscar por ID"
              value={filtros.id}
              onChange={(evento) => actualizarFiltro("id", evento.target.value)}
            />
          </div>

          <div className="col-12 col-md-5">
            <label htmlFor="filtro-nombre-producto" className="form-label">
              Nombre
            </label>
            <input
              id="filtro-nombre-producto"
              type="search"
              className="form-control"
              placeholder="Buscar por nombre"
              value={filtros.nombre}
              onChange={(evento) =>
                actualizarFiltro("nombre", evento.target.value)
              }
            />
          </div>

          <div className="col-12 col-md-3 text-end">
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
          Cargando productos...
        </div>
      )}

      {error && (
        <div className="alert alert-danger" role="alert">
          No se pudieron cargar los productos: {error.mensaje}
        </div>
      )}

      {!loading && !error && productosFiltrados.length === 0 && (
        <div className="alert alert-info">
          No hay productos que coincidan con los filtros.
        </div>
      )}

      {!loading && !error && productosFiltrados.length > 0 && (
        <div className="table-responsive panel-tabla">
          <table className="table table-hover align-middle mb-0">
            <thead>
              <tr>
                <th scope="col">ID</th>
                <th scope="col">Imagen</th>
                <th scope="col">Código</th>
                <th scope="col">Nombre</th>
                <th scope="col">Categoría</th>
                <th scope="col" className="text-end">
                  Precio
                </th>
                <th scope="col" className="text-end">
                  Stock
                </th>
                <th scope="col" className="text-end">
                  Acciones
                </th>
              </tr>
            </thead>
            <tbody>
              {productosFiltrados.map((producto) => (
                <tr key={producto.id}>
                  <td>{producto.id}</td>
                  <td>
                    {producto.imagenUrl ? (
                      <img
                        src={producto.imagenUrl}
                        alt={producto.nombre}
                        className="panel-tabla-imagen"
                      />
                    ) : (
                      <span className="text-muted small">Sin imagen</span>
                    )}
                  </td>
                  <td>{producto.codigo}</td>
                  <td>{producto.nombre}</td>
                  <td>{producto.categoriaNombre}</td>
                  <td className="text-end">
                    {formatearPrecio(producto.precioFinal ?? producto.precio)}
                  </td>
                  <td className="text-end">
                    {producto.stock}
                    {producto.stock <= (producto.stockCritico ?? 0) && (
                      <span className="badge text-bg-warning ms-2">
                        Crítico
                      </span>
                    )}
                  </td>
                  <td className="text-end">
                    <button
                      type="button"
                      className="btn btn-sm btn-outline-primary me-2"
                      aria-label={`Editar ${producto.nombre}`}
                      onClick={() => iniciarEdicion(producto)}
                    >
                      Editar
                    </button>
                    <button
                      type="button"
                      className="btn btn-sm btn-outline-danger"
                      aria-label={`Eliminar ${producto.nombre}`}
                      onClick={() => borrar(producto)}
                    >
                      Eliminar
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}

export default AdminProductos;

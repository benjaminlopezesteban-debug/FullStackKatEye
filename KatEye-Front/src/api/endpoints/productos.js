import api from "../client";

export async function listarProductos(params = {}) {
  const { data } = await api.get("/productos", { params });
  return data;
}

export async function obtenerProducto(id) {
  const { data } = await api.get(`/productos/${id}`);
  return data;
}

export async function listarRelacionados(id) {
  const { data } = await api.get(`/productos/${id}/relacionados`);
  return data;
}

export async function crearProducto(datos) {
  const { data } = await api.post("/productos", datos);
  return data;
}

export async function actualizarProducto(id, datos) {
  const { data } = await api.put(`/productos/${id}`, datos);
  return data;
}

export async function eliminarProducto(id) {
  await api.delete(`/productos/${id}`);
}

export async function listarImagenesProducto(id) {
  const { data } = await api.get(`/productos/${id}/imagenes`);
  return data;
}

export async function agregarImagenProducto(id, datos) {
  const { data } = await api.post(`/productos/${id}/imagenes`, datos);
  return data;
}

export async function eliminarImagenProducto(id, imagenId) {
  await api.delete(`/productos/${id}/imagenes/${imagenId}`);
}

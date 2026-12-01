export const ROL_ADMINISTRADOR = "ADMINISTRADOR";
export const ROL_VENDEDOR = "VENDEDOR";

function valorRol(rol) {
  if (!rol) return "";
  if (typeof rol === "string") return rol.trim().toUpperCase();
  return String(rol.nombre ?? rol.rol ?? "")
    .trim()
    .toUpperCase();
}

export function normalizarRol(rol) {
  return valorRol(rol);
}

export function obtenerRol(usuario) {
  return normalizarRol(usuario?.rol);
}

export function esAdministrador(usuario) {
  return obtenerRol(usuario) === ROL_ADMINISTRADOR;
}

export function esVendedor(usuario) {
  return obtenerRol(usuario) === ROL_VENDEDOR;
}

export function esStaff(usuario) {
  return esAdministrador(usuario) || esVendedor(usuario);
}

export function rutaPanel(usuario) {
  if (esAdministrador(usuario)) return "/admin/productos";
  if (esVendedor(usuario)) return "/vendedor/pedidos";
  return null;
}

import { describe, expect, it } from "vitest";
import {
  esAdministrador,
  esStaff,
  esVendedor,
  normalizarRol,
  obtenerRol,
  rutaPanel,
} from "../utils/roles";

describe("roles", () => {
  it("normaliza nombres y variantes en mayúsculas", () => {
    expect(normalizarRol("Administrador")).toBe("ADMINISTRADOR");
    expect(normalizarRol("  vendedor  ")).toBe("VENDEDOR");
    expect(normalizarRol({ nombre: "Administrador" })).toBe("ADMINISTRADOR");
    expect(normalizarRol(null)).toBe("");
  });

  it("obtiene el rol desde el usuario", () => {
    expect(obtenerRol({ rol: "Administrador" })).toBe("ADMINISTRADOR");
    expect(obtenerRol({ rol: { nombre: "Vendedor" } })).toBe("VENDEDOR");
    expect(obtenerRol(null)).toBe("");
  });

  it("identifica administradores, vendedores y staff", () => {
    const admin = { rol: "Administrador" };
    const vendedor = { rol: "VENDEDOR" };
    const cliente = { rol: "Cliente" };

    expect(esAdministrador(admin)).toBe(true);
    expect(esVendedor(admin)).toBe(false);
    expect(esStaff(admin)).toBe(true);

    expect(esAdministrador(vendedor)).toBe(false);
    expect(esVendedor(vendedor)).toBe(true);
    expect(esStaff(vendedor)).toBe(true);

    expect(esStaff(cliente)).toBe(false);
    expect(esStaff(null)).toBe(false);
  });

  it("resuelve la ruta del panel según el rol", () => {
    expect(rutaPanel({ rol: "Administrador" })).toBe("/admin/productos");
    expect(rutaPanel({ rol: "Vendedor" })).toBe("/vendedor/pedidos");
    expect(rutaPanel({ rol: "Cliente" })).toBeNull();
  });
});

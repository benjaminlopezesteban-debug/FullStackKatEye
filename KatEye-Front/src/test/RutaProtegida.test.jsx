import { render, screen } from "@testing-library/react";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import { describe, expect, it } from "vitest";
import RutaProtegida from "../components/RutaProtegida";
import { SesionContext } from "../context/SesionContext";
import { ROL_ADMINISTRADOR, ROL_VENDEDOR } from "../utils/roles";

function renderizar({
  usuario = null,
  cargando = false,
  roles = [ROL_ADMINISTRADOR],
  ruta = "/admin/productos",
} = {}) {
  render(
    <MemoryRouter initialEntries={[ruta]}>
      <SesionContext.Provider value={{ usuario, cargando }}>
        <Routes>
          <Route
            path="/iniciar-sesion"
            element={<div>Pantalla de login</div>}
          />
          <Route element={<RutaProtegida roles={roles} />}>
            <Route
              path="/admin/productos"
              element={<div>Contenido del panel admin</div>}
            />
            <Route
              path="/vendedor/pedidos"
              element={<div>Contenido del panel vendedor</div>}
            />
          </Route>
        </Routes>
      </SesionContext.Provider>
    </MemoryRouter>,
  );
}

describe("RutaProtegida", () => {
  it("muestra la carga mientras se hidrata la sesión", () => {
    renderizar({ cargando: true });

    expect(screen.getByRole("status")).toHaveTextContent("Cargando sesión...");
    expect(
      screen.queryByText("Contenido del panel admin"),
    ).not.toBeInTheDocument();
  });

  it("redirige a login cuando no hay sesión", () => {
    renderizar();

    expect(screen.getByText("Pantalla de login")).toBeInTheDocument();
    expect(
      screen.queryByText("Contenido del panel admin"),
    ).not.toBeInTheDocument();
  });

  it("muestra 403 cuando el rol no corresponde", () => {
    renderizar({ usuario: { nombre: "Ana", rol: "Cliente" } });

    expect(
      screen.getByRole("heading", { name: "Acceso denegado" }),
    ).toBeInTheDocument();
    expect(
      screen.queryByText("Contenido del panel admin"),
    ).not.toBeInTheDocument();
  });

  it("muestra 403 a un cliente en el panel vendedor", () => {
    renderizar({
      usuario: { nombre: "Ana", rol: "Cliente" },
      roles: [ROL_VENDEDOR],
      ruta: "/vendedor/pedidos",
    });

    expect(
      screen.getByRole("heading", { name: "Acceso denegado" }),
    ).toBeInTheDocument();
  });

  it("permite el acceso al administrador", () => {
    renderizar({ usuario: { nombre: "Ana", rol: "Administrador" } });

    expect(screen.getByText("Contenido del panel admin")).toBeInTheDocument();
  });

  it("permite el acceso al vendedor en su panel", () => {
    renderizar({
      usuario: { nombre: "Ana", rol: "Vendedor" },
      roles: [ROL_VENDEDOR],
      ruta: "/vendedor/pedidos",
    });

    expect(
      screen.getByText("Contenido del panel vendedor"),
    ).toBeInTheDocument();
  });

  it("normaliza roles en mayúsculas", () => {
    renderizar({ usuario: { nombre: "Ana", rol: "ADMINISTRADOR" } });

    expect(screen.getByText("Contenido del panel admin")).toBeInTheDocument();
  });
});

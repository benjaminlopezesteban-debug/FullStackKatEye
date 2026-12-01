import { render, screen } from "@testing-library/react";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import { describe, expect, it } from "vitest";
import PanelLayout from "../components/PanelLayout";
import { SesionContext } from "../context/SesionContext";

function renderizar(rol, ruta = "/admin/productos") {
  render(
    <MemoryRouter initialEntries={[ruta]}>
      <SesionContext.Provider
        value={{ usuario: { nombre: "Ana Pérez", rol }, cargando: false }}
      >
        <Routes>
          <Route path="/admin" element={<PanelLayout />}>
            <Route path="productos" element={<div>Contenido productos</div>} />
            <Route path="pagos" element={<div>Contenido pagos</div>} />
            <Route path="usuarios" element={<div>Contenido usuarios</div>} />
          </Route>
          <Route path="/vendedor" element={<PanelLayout />}>
            <Route path="pedidos" element={<div>Contenido pedidos</div>} />
          </Route>
        </Routes>
      </SesionContext.Provider>
    </MemoryRouter>,
  );
}

describe("PanelLayout", () => {
  it("muestra los apartados del administrador", () => {
    renderizar("Administrador");

    expect(
      screen.getByRole("heading", { name: "Administración" }),
    ).toBeInTheDocument();
    expect(screen.getByRole("link", { name: "Productos" })).toBeInTheDocument();
    expect(screen.getByRole("link", { name: "Pagos" })).toBeInTheDocument();
    expect(screen.getByRole("link", { name: "Usuarios" })).toBeInTheDocument();
    expect(
      screen.queryByRole("link", { name: "Pedidos" }),
    ).not.toBeInTheDocument();
  });

  it("muestra solo Pedidos al vendedor", () => {
    renderizar("Vendedor", "/vendedor/pedidos");

    expect(
      screen.getByRole("heading", { name: "Vendedor" }),
    ).toBeInTheDocument();
    expect(screen.getByRole("link", { name: "Pedidos" })).toBeInTheDocument();
    expect(
      screen.queryByRole("link", { name: "Productos" }),
    ).not.toBeInTheDocument();
  });

  it("marca el apartado activo y renderiza el contenido central", () => {
    renderizar("Administrador", "/admin/pagos");

    expect(screen.getByRole("link", { name: "Pagos" })).toHaveClass("active");
    expect(screen.getByRole("link", { name: "Productos" })).not.toHaveClass(
      "active",
    );
    expect(screen.getByText("Contenido pagos")).toBeInTheDocument();
  });

  it("muestra el nombre del usuario en el sidebar", () => {
    renderizar("Administrador");

    expect(screen.getByText("Ana Pérez")).toBeInTheDocument();
  });
});

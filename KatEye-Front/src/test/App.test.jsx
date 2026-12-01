import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import { describe, expect, it, vi } from "vitest";
import App from "../App";
import { CarritoContext } from "../context/CarritoContext";
import { SesionContext } from "../context/SesionContext";

const carrito = {
  lineas: [],
  total: 0,
  ahorro: 0,
  cantidadTotal: 0,
  agregarAlCarrito: vi.fn(),
  cambiarCantidad: vi.fn(),
  eliminarDelCarrito: vi.fn(),
  vaciarCarrito: vi.fn(),
};

function renderizar({ usuario, ruta }) {
  render(
    <MemoryRouter initialEntries={[ruta]}>
      <SesionContext.Provider
        value={{ usuario, cargando: false, cerrarSesion: vi.fn() }}
      >
        <CarritoContext.Provider value={carrito}>
          <App />
        </CarritoContext.Provider>
      </SesionContext.Provider>
    </MemoryRouter>,
  );
}

describe("App y rutas de paneles", () => {
  it("redirige /admin a productos para un administrador", async () => {
    renderizar({
      usuario: { nombre: "Ana Pérez", rol: "Administrador" },
      ruta: "/admin",
    });

    expect(
      await screen.findByRole("heading", { name: "Productos" }),
    ).toBeInTheDocument();
    expect(screen.getByRole("link", { name: "Panel" })).toHaveAttribute(
      "href",
      "/admin/productos",
    );
  });

  it("redirige /vendedor a pedidos para un vendedor", async () => {
    renderizar({
      usuario: { nombre: "Ana Pérez", rol: "Vendedor" },
      ruta: "/vendedor",
    });

    expect(
      await screen.findByRole("heading", { name: "Pedidos" }),
    ).toBeInTheDocument();
  });

  it("un cliente recibe 403 en el panel de administración", async () => {
    renderizar({
      usuario: { nombre: "Ana Pérez", rol: "Cliente" },
      ruta: "/admin/productos",
    });

    expect(
      await screen.findByRole("heading", { name: "Acceso denegado" }),
    ).toBeInTheDocument();
  });
});

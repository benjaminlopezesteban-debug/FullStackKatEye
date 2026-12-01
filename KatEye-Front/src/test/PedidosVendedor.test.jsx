import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { beforeEach, describe, expect, it } from "vitest";
import PedidosVendedor, { fechaLocal } from "../views/vendedor/PedidosVendedor";
import { server } from "./mocks/server";

const PEDIDOS = [
  {
    id: 1,
    numero: "20261130-0001",
    creadoEn: "2026-11-30T15:00:00Z",
    usuarioId: 1,
    contactoNombre: "Ana Pérez",
    contactoCorreo: "ana@example.com",
    estado: "PAGADO",
    total: 19990,
  },
  {
    id: 2,
    numero: "20261129-0001",
    creadoEn: "2026-11-29T15:00:00Z",
    usuarioId: 2,
    contactoNombre: "Beatriz Soto",
    contactoCorreo: "beatriz@example.com",
    estado: "PENDIENTE_PAGO",
    total: 12990,
  },
  {
    id: 3,
    numero: "20261128-0001",
    creadoEn: "2026-11-28T15:00:00Z",
    usuarioId: null,
    contactoNombre: "Cliente Invitado",
    contactoCorreo: "invitado@example.com",
    estado: "CANCELADO",
    total: 5000,
  },
];

function renderizarPedidos() {
  render(<PedidosVendedor />);
}

async function esperarPedidos() {
  await screen.findByText("20261130-0001");
  await screen.findByText("20261129-0001");
  await screen.findByText("20261128-0001");
}

describe("PedidosVendedor", () => {
  beforeEach(() => {
    server.use(http.get("*/api/v1/pedidos", () => HttpResponse.json(PEDIDOS)));
  });

  it("lista los pedidos con cliente, estado y total", async () => {
    renderizarPedidos();
    await esperarPedidos();

    expect(screen.getByText("Ana Pérez")).toBeInTheDocument();
    expect(screen.getByText("Beatriz Soto")).toBeInTheDocument();
    expect(screen.getByText("Cliente Invitado")).toBeInTheDocument();
    expect(screen.getByText("PAGADO")).toBeInTheDocument();
    expect(screen.getByText("PENDIENTE PAGO")).toBeInTheDocument();
    expect(screen.getByText("Invitado")).toBeInTheDocument();
    expect(screen.getByText(/\$19\.990/)).toBeInTheDocument();
    expect(screen.getByText("3 de 3")).toBeInTheDocument();
  });

  it("filtra por número de pedido", async () => {
    const usuario = userEvent.setup();
    renderizarPedidos();
    await esperarPedidos();

    await usuario.type(screen.getByLabelText("Número"), "20261129");

    await waitFor(() => {
      expect(screen.queryByText("20261130-0001")).not.toBeInTheDocument();
    });
    expect(screen.getByText("20261129-0001")).toBeInTheDocument();
    expect(screen.queryByText("20261128-0001")).not.toBeInTheDocument();
  });

  it("filtra por fecha de creación", async () => {
    renderizarPedidos();
    await esperarPedidos();

    fireEvent.change(screen.getByLabelText("Fecha"), {
      target: { value: fechaLocal(PEDIDOS[1].creadoEn) },
    });

    await waitFor(() => {
      expect(screen.queryByText("20261130-0001")).not.toBeInTheDocument();
    });
    expect(screen.getByText("20261129-0001")).toBeInTheDocument();
    expect(screen.queryByText("20261128-0001")).not.toBeInTheDocument();
  });

  it("filtra por nombre de usuario", async () => {
    const usuario = userEvent.setup();
    renderizarPedidos();
    await esperarPedidos();

    await usuario.type(screen.getByLabelText("Usuario"), "Beatriz");

    await waitFor(() => {
      expect(screen.queryByText("20261130-0001")).not.toBeInTheDocument();
    });
    expect(screen.getByText("20261129-0001")).toBeInTheDocument();
  });

  it("filtra por ID de usuario", async () => {
    const usuario = userEvent.setup();
    renderizarPedidos();
    await esperarPedidos();

    await usuario.type(screen.getByLabelText("Usuario"), "1");

    await waitFor(() => {
      expect(screen.queryByText("20261129-0001")).not.toBeInTheDocument();
    });
    expect(screen.getByText("20261130-0001")).toBeInTheDocument();
  });

  it("filtra por correo", async () => {
    const usuario = userEvent.setup();
    renderizarPedidos();
    await esperarPedidos();

    await usuario.type(screen.getByLabelText("Correo"), "invitado");

    await waitFor(() => {
      expect(screen.queryByText("20261130-0001")).not.toBeInTheDocument();
    });
    expect(screen.getByText("20261128-0001")).toBeInTheDocument();
  });

  it("muestra el aviso cuando ningún pedido coincide", async () => {
    const usuario = userEvent.setup();
    renderizarPedidos();
    await esperarPedidos();

    await usuario.type(screen.getByLabelText("Número"), "sin-coincidencias");

    expect(
      await screen.findByText("No hay pedidos que coincidan con los filtros."),
    ).toBeInTheDocument();
  });

  it("limpia los filtros y recupera todos los pedidos", async () => {
    const usuario = userEvent.setup();
    renderizarPedidos();
    await esperarPedidos();

    await usuario.type(screen.getByLabelText("Número"), "20261129");
    await screen.findByText("20261129-0001");
    expect(screen.queryByText("20261130-0001")).not.toBeInTheDocument();

    await usuario.click(
      screen.getByRole("button", { name: "Limpiar filtros" }),
    );

    await esperarPedidos();
  });

  it("muestra un error cuando la API falla", async () => {
    server.use(
      http.get("*/api/v1/pedidos", () =>
        HttpResponse.json({ mensaje: "Fallo de pedidos" }, { status: 500 }),
      ),
    );
    renderizarPedidos();

    expect(await screen.findByRole("alert")).toHaveTextContent(
      "Fallo de pedidos",
    );
  });
});

describe("fechaLocal", () => {
  it("devuelve una fecha ISO local para el input date", () => {
    expect(fechaLocal("2026-11-29T15:00:00Z")).toMatch(/^\d{4}-\d{2}-\d{2}$/);
  });

  it("devuelve cadena vacía para una fecha inválida", () => {
    expect(fechaLocal("no-es-fecha")).toBe("");
  });
});

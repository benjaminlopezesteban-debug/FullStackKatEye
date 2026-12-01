import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { http, HttpResponse } from "msw";
import { beforeEach, describe, expect, it } from "vitest";
import AdminPagos from "../views/admin/AdminPagos";
import { server } from "./mocks/server";

const PAGOS = [
  {
    id: 1,
    pedidoId: 10,
    numeroPedido: "20261130-0001",
    monto: 19990,
    estado: "APROBADA",
    fecha: "2026-11-30T15:00:00Z",
    codigoRespuesta: "00",
    motivo: null,
    referenciaExterna: "SIM-001",
  },
  {
    id: 2,
    pedidoId: 11,
    numeroPedido: "20261129-0001",
    monto: 12990,
    estado: "RECHAZADA",
    fecha: "2026-11-29T15:00:00Z",
    codigoRespuesta: "05",
    motivo: "Rechazo simulado",
    referenciaExterna: "SIM-002",
  },
];

function fechaLocal(valor) {
  const fecha = new Date(valor);
  return [
    fecha.getFullYear(),
    String(fecha.getMonth() + 1).padStart(2, "0"),
    String(fecha.getDate()).padStart(2, "0"),
  ].join("-");
}

function renderizarPagos() {
  render(<AdminPagos />);
}

async function esperarPagos() {
  await screen.findByText("20261130-0001");
  await screen.findByText("20261129-0001");
}

describe("AdminPagos", () => {
  beforeEach(() => {
    server.use(http.get("*/api/v1/pagos", () => HttpResponse.json(PAGOS)));
  });

  it("lista los pagos con fecha, monto y estado", async () => {
    renderizarPagos();
    await esperarPagos();

    expect(screen.getByText("APROBADA")).toBeInTheDocument();
    expect(screen.getByText("RECHAZADA")).toBeInTheDocument();
    expect(screen.getByText("SIM-001")).toBeInTheDocument();
    expect(screen.getByText("SIM-002")).toBeInTheDocument();
    expect(screen.getByText(/\$19\.990/)).toBeInTheDocument();
    expect(screen.getByText("2 de 2")).toBeInTheDocument();
  });

  it("no ofrece acciones de escritura", async () => {
    renderizarPagos();
    await esperarPagos();

    expect(
      screen.queryByRole("button", { name: /nuevo/i }),
    ).not.toBeInTheDocument();
    expect(
      screen.queryByRole("button", { name: /editar/i }),
    ).not.toBeInTheDocument();
    expect(
      screen.queryByRole("button", { name: /eliminar/i }),
    ).not.toBeInTheDocument();
  });

  it("filtra por fecha", async () => {
    renderizarPagos();
    await esperarPagos();

    fireEvent.change(screen.getByLabelText("Fecha"), {
      target: { value: fechaLocal(PAGOS[1].fecha) },
    });

    await waitFor(() => {
      expect(screen.queryByText("20261130-0001")).not.toBeInTheDocument();
    });
    expect(screen.getByText("20261129-0001")).toBeInTheDocument();
  });

  it("muestra el aviso cuando no hay pagos en la fecha", async () => {
    renderizarPagos();
    await esperarPagos();

    fireEvent.change(screen.getByLabelText("Fecha"), {
      target: { value: "2026-01-01" },
    });

    expect(
      await screen.findByText("No hay pagos que coincidan con el filtro."),
    ).toBeInTheDocument();
  });

  it("muestra un error cuando la API falla", async () => {
    server.use(
      http.get("*/api/v1/pagos", () =>
        HttpResponse.json({ mensaje: "Fallo de pagos" }, { status: 500 }),
      ),
    );
    renderizarPagos();

    expect(await screen.findByRole("alert")).toHaveTextContent(
      "Fallo de pagos",
    );
  });
});

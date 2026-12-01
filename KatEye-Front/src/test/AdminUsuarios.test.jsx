import { render, screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import AdminUsuarios from "../views/admin/AdminUsuarios";
import { SesionContext } from "../context/SesionContext";
import { server } from "./mocks/server";

const ROLES = [
  { id: 1, nombre: "Administrador" },
  { id: 2, nombre: "Vendedor" },
  { id: 3, nombre: "Cliente" },
];

const USUARIOS_BASE = [
  {
    id: 1,
    nombre: "Administrador KatEye",
    correo: "admin@kateye.cl",
    rol: "Administrador",
    activo: true,
  },
  {
    id: 2,
    nombre: "Vendedor KatEye",
    correo: "vendedor@kateye.cl",
    rol: "Vendedor",
    activo: true,
  },
  {
    id: 3,
    nombre: "Cliente Uno",
    correo: "cliente@example.com",
    rol: "Cliente",
    activo: true,
  },
  {
    id: 4,
    nombre: "Cliente Inactivo",
    correo: "inactivo@example.com",
    rol: "Cliente",
    activo: false,
  },
];

let usuarios;

function configurarApi() {
  usuarios = USUARIOS_BASE.map((usuario) => ({ ...usuario }));

  server.use(
    http.get("*/api/v1/roles", () => HttpResponse.json(ROLES)),
    http.get("*/api/v1/usuarios", () => HttpResponse.json(usuarios)),
    http.patch("*/api/v1/usuarios/:id/rol", async ({ request, params }) => {
      const { rolId } = await request.json();
      const rol = ROLES.find((item) => item.id === Number(rolId));
      usuarios = usuarios.map((usuario) =>
        usuario.id === Number(params.id)
          ? { ...usuario, rol: rol?.nombre ?? usuario.rol }
          : usuario,
      );
      return HttpResponse.json(
        usuarios.find((usuario) => usuario.id === Number(params.id)),
      );
    }),
    http.delete("*/api/v1/usuarios/:id", ({ params }) => {
      usuarios = usuarios.map((usuario) =>
        usuario.id === Number(params.id)
          ? { ...usuario, activo: false }
          : usuario,
      );
      return new HttpResponse(null, { status: 204 });
    }),
  );
}

function renderizarUsuarios() {
  render(
    <SesionContext.Provider
      value={{
        usuario: {
          id: 1,
          nombre: "Administrador KatEye",
          rol: "Administrador",
        },
        cargando: false,
      }}
    >
      <AdminUsuarios />
    </SesionContext.Provider>,
  );
}

async function esperarUsuarios() {
  await screen.findByText("Administrador KatEye");
  await screen.findByText("Vendedor KatEye");
  await screen.findByText("Cliente Uno");
  await screen.findByText("Cliente Inactivo");
}

describe("AdminUsuarios", () => {
  beforeEach(() => {
    configurarApi();
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it("lista usuarios con rol y estado", async () => {
    renderizarUsuarios();
    await esperarUsuarios();

    expect(screen.getByText("admin@kateye.cl")).toBeInTheDocument();
    expect(screen.getByText("vendedor@kateye.cl")).toBeInTheDocument();
    expect(screen.getByText("cliente@example.com")).toBeInTheDocument();
    expect(screen.getByText("inactivo@example.com")).toBeInTheDocument();
    expect(screen.getByText("4 de 4")).toBeInTheDocument();

    const selectorRol = screen.getByLabelText("Rol de Cliente Uno");
    ["Cliente", "Vendedor", "Administrador"].forEach((rol) => {
      expect(
        within(selectorRol).getByRole("option", { name: rol }),
      ).toBeInTheDocument();
    });
  });

  it("busca por nombre, correo o ID", async () => {
    const usuario = userEvent.setup();
    renderizarUsuarios();
    await esperarUsuarios();

    await usuario.type(screen.getByLabelText("Buscar"), "vendedor");
    await waitFor(() => {
      expect(screen.queryByText("Cliente Uno")).not.toBeInTheDocument();
    });
    expect(screen.getByText("Vendedor KatEye")).toBeInTheDocument();

    await usuario.clear(screen.getByLabelText("Buscar"));
    await usuario.type(screen.getByLabelText("Buscar"), "3");
    await waitFor(() => {
      expect(screen.queryByText("Vendedor KatEye")).not.toBeInTheDocument();
    });
    expect(screen.getByText("Cliente Uno")).toBeInTheDocument();
  });

  it("filtra por rol", async () => {
    const usuario = userEvent.setup();
    renderizarUsuarios();
    await esperarUsuarios();

    await usuario.selectOptions(screen.getByLabelText("Rol"), "Vendedor");

    await waitFor(() => {
      expect(
        screen.queryByText("Administrador KatEye"),
      ).not.toBeInTheDocument();
    });
    expect(screen.getByText("Vendedor KatEye")).toBeInTheDocument();
  });

  it("bloquea el rol y la desactivación de la cuenta propia", async () => {
    renderizarUsuarios();
    await esperarUsuarios();

    expect(screen.getByLabelText("Rol de Administrador KatEye")).toBeDisabled();
    expect(
      screen.getByRole("button", { name: "Desactivar Administrador KatEye" }),
    ).toBeDisabled();
  });

  it("bloquea acciones sobre usuarios inactivos", async () => {
    renderizarUsuarios();
    await esperarUsuarios();

    expect(screen.getByLabelText("Rol de Cliente Inactivo")).toBeDisabled();
    expect(
      screen.getByRole("button", { name: "Desactivar Cliente Inactivo" }),
    ).toBeDisabled();
  });

  it("cambia el rol de un usuario y refresca la tabla", async () => {
    const usuario = userEvent.setup();
    renderizarUsuarios();
    await esperarUsuarios();

    await usuario.selectOptions(
      screen.getByLabelText("Rol de Cliente Uno"),
      "2",
    );

    expect(
      await screen.findByText("Rol de Cliente Uno actualizado correctamente."),
    ).toBeInTheDocument();
    await waitFor(() => {
      expect(screen.getByLabelText("Rol de Cliente Uno")).toHaveValue("2");
    });
  });

  it("desactiva un usuario con confirmación", async () => {
    const usuario = userEvent.setup();
    vi.spyOn(window, "confirm").mockReturnValue(true);
    renderizarUsuarios();
    await esperarUsuarios();

    await usuario.click(
      screen.getByRole("button", { name: "Desactivar Cliente Uno" }),
    );

    expect(
      await screen.findByText("Usuario Cliente Uno desactivado correctamente."),
    ).toBeInTheDocument();
    await waitFor(() => {
      expect(
        screen.getByRole("button", { name: "Desactivar Cliente Uno" }),
      ).toBeDisabled();
    });
  });

  it("no desactiva si se cancela la confirmación", async () => {
    const usuario = userEvent.setup();
    vi.spyOn(window, "confirm").mockReturnValue(false);
    renderizarUsuarios();
    await esperarUsuarios();

    await usuario.click(
      screen.getByRole("button", { name: "Desactivar Cliente Uno" }),
    );

    expect(
      screen.getByRole("button", { name: "Desactivar Cliente Uno" }),
    ).toBeEnabled();
  });

  it("muestra el error del backend al cambiar el rol", async () => {
    server.use(
      http.patch("*/api/v1/usuarios/:id/rol", () =>
        HttpResponse.json(
          { mensaje: "No se puede quitar el rol al ultimo administrador" },
          { status: 409 },
        ),
      ),
    );
    const usuario = userEvent.setup();
    renderizarUsuarios();
    await esperarUsuarios();

    await usuario.selectOptions(
      screen.getByLabelText("Rol de Cliente Uno"),
      "1",
    );

    expect(await screen.findByRole("alert")).toHaveTextContent(
      "No se puede quitar el rol al ultimo administrador",
    );
  });
});

import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import AdminProductos from "../views/admin/AdminProductos";
import { server } from "./mocks/server";

const CATEGORIAS = [
  { id: 1, nombre: "Skincare", slug: "skincare", orden: 1 },
  { id: 2, nombre: "Maquillaje", slug: "maquillaje", orden: 2 },
];

const PRODUCTOS_BASE = [
  {
    id: 1,
    codigo: "KAT-001",
    nombre: "Sérum Vitamina C",
    descripcion: "Sérum facial.",
    precio: 19990,
    stock: 25,
    stockCritico: 5,
    categoriaId: 1,
    categoriaNombre: "Skincare",
  },
  {
    id: 2,
    codigo: "KAT-004",
    nombre: "Base Líquida HD",
    descripcion: "Cobertura media.",
    precio: 12990,
    stock: 8,
    stockCritico: 4,
    categoriaId: 2,
    categoriaNombre: "Maquillaje",
  },
];

let productos;
let imagenes;
let siguienteId;

function nombreCategoria(categoriaId) {
  return (
    CATEGORIAS.find((categoria) => categoria.id === categoriaId)?.nombre ?? ""
  );
}

function aResponse(producto) {
  return {
    ...producto,
    precioOferta: null,
    precioFinal: producto.precio,
    imagenUrl: imagenes[producto.id]?.[0]?.url ?? null,
    activo: true,
  };
}

function configurarApi() {
  productos = PRODUCTOS_BASE.map((producto) => ({ ...producto }));
  imagenes = {
    1: [
      {
        id: 1,
        productoId: 1,
        url: "https://cdn.example.com/serum.jpg",
        orden: 0,
      },
    ],
  };
  siguienteId = 20;

  server.use(
    http.get("*/api/v1/categorias", () => HttpResponse.json(CATEGORIAS)),
    http.get("*/api/v1/productos", () =>
      HttpResponse.json(productos.map(aResponse)),
    ),
    http.post("*/api/v1/productos", async ({ request }) => {
      const datos = await request.json();
      const producto = {
        id: siguienteId++,
        ...datos,
        categoriaNombre: nombreCategoria(datos.categoriaId),
      };
      productos.push(producto);
      return HttpResponse.json(aResponse(producto), { status: 201 });
    }),
    http.put("*/api/v1/productos/:id", async ({ request, params }) => {
      const id = Number(params.id);
      const datos = await request.json();
      productos = productos.map((producto) =>
        producto.id === id
          ? {
              ...producto,
              ...datos,
              categoriaNombre: nombreCategoria(datos.categoriaId),
            }
          : producto,
      );
      return HttpResponse.json(aResponse(productos.find((p) => p.id === id)));
    }),
    http.delete("*/api/v1/productos/:id", ({ params }) => {
      productos = productos.filter(
        (producto) => producto.id !== Number(params.id),
      );
      return new HttpResponse(null, { status: 204 });
    }),
    http.get("*/api/v1/productos/:id/imagenes", ({ params }) =>
      HttpResponse.json(imagenes[Number(params.id)] ?? []),
    ),
    http.post(
      "*/api/v1/productos/:id/imagenes",
      async ({ request, params }) => {
        const id = Number(params.id);
        const datos = await request.json();
        const imagen = { id: siguienteId++, productoId: id, ...datos };
        imagenes[id] = [imagen];
        return HttpResponse.json(imagen, { status: 201 });
      },
    ),
    http.delete("*/api/v1/productos/:id/imagenes/:imagenId", ({ params }) => {
      const id = Number(params.id);
      const imagenId = Number(params.imagenId);
      imagenes[id] = (imagenes[id] ?? []).filter(
        (imagen) => imagen.id !== imagenId,
      );
      return new HttpResponse(null, { status: 204 });
    }),
  );
}

function renderizarAdmin() {
  render(<AdminProductos />);
}

async function esperarProductos() {
  await screen.findByText("Sérum Vitamina C");
  await screen.findByText("Base Líquida HD");
}

async function completarFormulario({ codigo, nombre, precio, stock, imagen }) {
  const usuario = userEvent.setup();
  await usuario.click(screen.getByRole("button", { name: "Nuevo producto" }));
  await usuario.type(screen.getByLabelText("Código"), codigo);
  await usuario.type(
    screen.getByLabelText("Nombre", { selector: "#producto-nombre" }),
    nombre,
  );
  await usuario.selectOptions(screen.getByLabelText("Categoría"), "1");
  await usuario.type(screen.getByLabelText("Precio"), String(precio));
  await usuario.type(screen.getByLabelText("Stock"), String(stock));
  if (imagen) await usuario.type(screen.getByLabelText("Imagen URL"), imagen);
  return usuario;
}

describe("AdminProductos", () => {
  beforeEach(() => {
    configurarApi();
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it("lista los productos del backend", async () => {
    renderizarAdmin();
    await esperarProductos();

    expect(screen.getByText("KAT-001")).toBeInTheDocument();
    expect(screen.getByText("KAT-004")).toBeInTheDocument();
    expect(screen.getByText("Skincare")).toBeInTheDocument();
    expect(screen.getByText("Maquillaje")).toBeInTheDocument();
    expect(screen.getByAltText("Sérum Vitamina C")).toHaveAttribute(
      "src",
      "https://cdn.example.com/serum.jpg",
    );
  });

  it("filtra por ID y por nombre", async () => {
    const usuario = userEvent.setup();
    renderizarAdmin();
    await esperarProductos();

    await usuario.type(screen.getByLabelText("ID"), "2");
    await waitFor(() => {
      expect(screen.queryByText("Sérum Vitamina C")).not.toBeInTheDocument();
    });
    expect(screen.getByText("Base Líquida HD")).toBeInTheDocument();

    await usuario.click(
      screen.getByRole("button", { name: "Limpiar filtros" }),
    );
    await esperarProductos();

    await usuario.type(
      screen.getByLabelText("Nombre", { selector: "#filtro-nombre-producto" }),
      "Sérum",
    );
    await waitFor(() => {
      expect(screen.queryByText("Base Líquida HD")).not.toBeInTheDocument();
    });
    expect(screen.getByText("Sérum Vitamina C")).toBeInTheDocument();
  });

  it("crea un producto y asocia su imagen por URL", async () => {
    renderizarAdmin();
    await esperarProductos();

    const usuario = await completarFormulario({
      codigo: "KAT-010",
      nombre: "Nuevo Producto",
      precio: 9990,
      stock: 10,
      imagen: "https://cdn.example.com/nuevo.jpg",
    });
    await usuario.click(screen.getByRole("button", { name: "Guardar" }));

    expect(
      await screen.findByText("Producto creado correctamente."),
    ).toBeInTheDocument();
    expect(await screen.findByText("Nuevo Producto")).toBeInTheDocument();
    expect(screen.getByAltText("Nuevo Producto")).toHaveAttribute(
      "src",
      "https://cdn.example.com/nuevo.jpg",
    );
  });

  it("edita un producto y reemplaza su imagen", async () => {
    const usuario = userEvent.setup();
    renderizarAdmin();
    await esperarProductos();

    await usuario.click(
      screen.getByRole("button", { name: "Editar Sérum Vitamina C" }),
    );
    const nombre = screen.getByLabelText("Nombre", {
      selector: "#producto-nombre",
    });
    await usuario.clear(nombre);
    await usuario.type(nombre, "Sérum Actualizado");

    const imagen = screen.getByLabelText("Imagen URL");
    await usuario.clear(imagen);
    await usuario.type(imagen, "https://cdn.example.com/serum-2.jpg");
    expect(screen.getByAltText("Vista previa del producto")).toHaveAttribute(
      "src",
      "https://cdn.example.com/serum-2.jpg",
    );

    await usuario.click(screen.getByRole("button", { name: "Guardar" }));

    expect(
      await screen.findByText("Producto actualizado correctamente."),
    ).toBeInTheDocument();
    expect(await screen.findByText("Sérum Actualizado")).toBeInTheDocument();
    expect(screen.getByAltText("Sérum Actualizado")).toHaveAttribute(
      "src",
      "https://cdn.example.com/serum-2.jpg",
    );
  });

  it("elimina un producto con confirmación", async () => {
    const usuario = userEvent.setup();
    vi.spyOn(window, "confirm").mockReturnValue(true);
    renderizarAdmin();
    await esperarProductos();

    await usuario.click(
      screen.getByRole("button", { name: "Eliminar Base Líquida HD" }),
    );

    expect(
      await screen.findByText("Producto eliminado correctamente."),
    ).toBeInTheDocument();
    await waitFor(() => {
      expect(screen.queryByText("Base Líquida HD")).not.toBeInTheDocument();
    });
  });

  it("no elimina si el usuario cancela la confirmación", async () => {
    const usuario = userEvent.setup();
    vi.spyOn(window, "confirm").mockReturnValue(false);
    renderizarAdmin();
    await esperarProductos();

    await usuario.click(
      screen.getByRole("button", { name: "Eliminar Base Líquida HD" }),
    );

    expect(screen.getByText("Base Líquida HD")).toBeInTheDocument();
  });

  it("muestra el error del backend al guardar", async () => {
    server.use(
      http.post("*/api/v1/productos", () =>
        HttpResponse.json({ mensaje: "Código duplicado" }, { status: 409 }),
      ),
    );
    renderizarAdmin();
    await esperarProductos();

    const usuario = await completarFormulario({
      codigo: "KAT-001",
      nombre: "Producto duplicado",
      precio: 1000,
      stock: 1,
    });
    await usuario.click(screen.getByRole("button", { name: "Guardar" }));

    expect(await screen.findByRole("alert")).toHaveTextContent(
      "Código duplicado",
    );
  });
});

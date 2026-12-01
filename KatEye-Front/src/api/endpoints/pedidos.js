import api from "../client";

export async function listarPedidos() {
  const { data } = await api.get("/pedidos");
  return data;
}

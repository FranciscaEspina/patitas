import api from "./api";

export async function crearOrden(orden) {
  const { data } = await api.post("/ordenes", orden);
  return data;
}

// Todas las órdenes: solo ADMINISTRADOR y VENDEDOR
export async function listarOrdenes() {
  const { data } = await api.get("/ordenes");
  return data;
}

// Historial del usuario con sesión iniciada
export async function misOrdenes() {
  const { data } = await api.get("/ordenes/mis-ordenes");
  return data;
}

export async function obtenerOrden(id) {
  const { data } = await api.get(`/ordenes/${id}`);
  return data;
}

// Cambiar estado / dirección de una orden: ADMINISTRADOR y VENDEDOR
export async function actualizarOrden(id, datos) {
  const { data } = await api.put(`/ordenes/${id}`, datos);
  return data;
}

// Eliminar una orden: solo ADMINISTRADOR
export async function eliminarOrden(id) {
  await api.delete(`/ordenes/${id}`);
}

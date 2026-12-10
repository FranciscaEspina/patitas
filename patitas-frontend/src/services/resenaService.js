import api from "./api";

// Lectura pública. Escritura: usuario con sesión (autor de la reseña o ADMINISTRADOR).
export async function listarResenas(productoId) {
  const { data } = await api.get("/resenas", { params: productoId ? { productoId } : {} });
  return data;
}

export async function obtenerResena(id) {
  const { data } = await api.get(`/resenas/${id}`);
  return data;
}

export async function crearResena(resena) {
  const { data } = await api.post("/resenas", resena);
  return data;
}

export async function actualizarResena(id, resena) {
  const { data } = await api.put(`/resenas/${id}`, resena);
  return data;
}

export async function eliminarResena(id) {
  await api.delete(`/resenas/${id}`);
}

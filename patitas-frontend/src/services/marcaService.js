import api from "./api";

export async function listarMarcas() {
  const { data } = await api.get("/marcas");
  return data;
}

export async function obtenerMarca(id) {
  const { data } = await api.get(`/marcas/${id}`);
  return data;
}

// Escritura: solo ADMINISTRADOR (el backend valida el rol con @PreAuthorize)
export async function crearMarca(marca) {
  const { data } = await api.post("/marcas", marca);
  return data;
}

export async function actualizarMarca(id, marca) {
  const { data } = await api.put(`/marcas/${id}`, marca);
  return data;
}

export async function eliminarMarca(id) {
  await api.delete(`/marcas/${id}`);
}

import api from "./api";

// Lectura: ADMINISTRADOR y VENDEDOR. Escritura: solo ADMINISTRADOR.
export async function listarProveedores() {
  const { data } = await api.get("/proveedores");
  return data;
}

export async function obtenerProveedor(id) {
  const { data } = await api.get(`/proveedores/${id}`);
  return data;
}

export async function crearProveedor(proveedor) {
  const { data } = await api.post("/proveedores", proveedor);
  return data;
}

export async function actualizarProveedor(id, proveedor) {
  const { data } = await api.put(`/proveedores/${id}`, proveedor);
  return data;
}

export async function eliminarProveedor(id) {
  await api.delete(`/proveedores/${id}`);
}

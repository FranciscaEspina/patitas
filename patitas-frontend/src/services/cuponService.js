import api from "./api";

// Lectura: ADMINISTRADOR y VENDEDOR. Escritura: solo ADMINISTRADOR.
export async function listarCupones() {
  const { data } = await api.get("/cupones");
  return data;
}

export async function obtenerCupon(id) {
  const { data } = await api.get(`/cupones/${id}`);
  return data;
}

export async function crearCupon(cupon) {
  const { data } = await api.post("/cupones", cupon);
  return data;
}

export async function actualizarCupon(id, cupon) {
  const { data } = await api.put(`/cupones/${id}`, cupon);
  return data;
}

export async function eliminarCupon(id) {
  await api.delete(`/cupones/${id}`);
}

// Público: se usa en el checkout para comprobar un cupón antes de pagar
export async function validarCupon(codigo) {
  const { data } = await api.get(`/cupones/validar/${encodeURIComponent(codigo.trim())}`);
  return data;
}

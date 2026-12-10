import { useEffect, useState } from "react";
import { useAuth } from "../context/useAuth";
import AdminSidebar from "./AdminSidebar";
import { listarResenas, crearResena, actualizarResena, eliminarResena } from "../services/resenaService";
import { listarProductos } from "../services/productoService";
import { mensajeError, erroresCampos } from "../services/api";
import { fechaLegible } from "../utils/formato";

// CRUD completo de reseñas: el Administrador crea, edita y elimina; el Vendedor solo consulta.
export default function AdminResenas() {
  const { usuario } = useAuth();
  const esAdmin = usuario.rol === "ADMINISTRADOR";

  const [resenas, setResenas] = useState([]);
  const [productos, setProductos] = useState([]);
  const [form, setForm] = useState({ productoId: "", calificacion: 5, comentario: "" });
  const [editandoId, setEditandoId] = useState(null);
  const [errores, setErrores] = useState({});
  const [error, setError] = useState("");
  const [exito, setExito] = useState("");

  // "recarga" se incrementa para volver a consultar la API después de crear o editar
  const [recarga, setRecarga] = useState(0);
  const cargar = () => setRecarga((n) => n + 1);

  useEffect(() => {
    let activo = true;
    Promise.all([listarResenas(), listarProductos()])
      .then(([lista, prods]) => {
        if (!activo) return;
        setResenas(lista);
        setProductos(prods);
        setForm((f) => (f.productoId || prods.length === 0 ? f : { ...f, productoId: prods[0].id }));
      })
      .catch((e) => {
        if (activo) setError(mensajeError(e, "No se pudieron cargar las reseñas."));
      });
    return () => {
      activo = false;
    };
  }, [recarga]);

  const limpiar = () => {
    setForm({ productoId: productos[0]?.id || "", calificacion: 5, comentario: "" });
    setEditandoId(null);
    setErrores({});
  };

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const guardar = async (e) => {
    e.preventDefault();
    setError("");
    setExito("");
    setErrores({});
    const datos = {
      productoId: Number(form.productoId),
      calificacion: Number(form.calificacion),
      comentario: form.comentario,
    };
    try {
      if (editandoId) await actualizarResena(editandoId, datos);
      else await crearResena(datos);
      setExito(editandoId ? "Reseña actualizada." : "Reseña creada.");
      limpiar();
      cargar();
    } catch (err) {
      const campos = erroresCampos(err);
      if (Object.keys(campos).length > 0) setErrores(campos);
      else setError(mensajeError(err, "No se pudo guardar la reseña."));
    }
  };

  const editar = (r) => {
    setEditandoId(r.id);
    setForm({ productoId: r.productoId, calificacion: r.calificacion, comentario: r.comentario || "" });
    setErrores({});
    setError("");
    setExito("");
  };

  const eliminar = async (r) => {
    if (!window.confirm(`¿Eliminar la reseña #${r.id}?`)) return;
    setError("");
    setExito("");
    try {
      await eliminarResena(r.id);
      setResenas((lista) => lista.filter((x) => x.id !== r.id));
      setExito("Reseña eliminada.");
    } catch (err) {
      setError(mensajeError(err, "No se pudo eliminar la reseña."));
    }
  };

  return (
    <div className="admin-layout">
      <AdminSidebar activo="resenas" />

      <main className="admin-content">
        <h1>Reseñas</h1>
        {error && <div className="alert alert-danger">{error}</div>}
        {exito && <div className="alert alert-success">{exito}</div>}

        {!esAdmin && (
          <div className="alert alert-warning">
            Estás conectado como <strong>Vendedor</strong>: solo puedes visualizar las reseñas.
          </div>
        )}

        {esAdmin && (
          <form onSubmit={guardar} noValidate className="form-box" style={{ maxWidth: "560px", marginBottom: "1.5rem" }}>
            <h3>{editandoId ? `Editar reseña #${editandoId}` : "Nueva reseña"}</h3>
            <div className={`form-group ${errores.productoId ? "invalid" : ""}`}>
              <label>Producto</label>
              <select name="productoId" value={form.productoId} onChange={handleChange} disabled={Boolean(editandoId)}>
                {productos.map((p) => <option key={p.id} value={p.id}>{p.nombre}</option>)}
              </select>
              {errores.productoId && <small className="error-message" style={{ display: "block" }}>{errores.productoId}</small>}
            </div>
            <div className={`form-group ${errores.calificacion ? "invalid" : ""}`}>
              <label>Calificación</label>
              <select name="calificacion" value={form.calificacion} onChange={handleChange}>
                {[5, 4, 3, 2, 1].map((n) => <option key={n} value={n}>{"★".repeat(n)} ({n})</option>)}
              </select>
              {errores.calificacion && <small className="error-message" style={{ display: "block" }}>{errores.calificacion}</small>}
            </div>
            <div className={`form-group ${errores.comentario ? "invalid" : ""}`}>
              <label>Comentario</label>
              <textarea name="comentario" rows="3" maxLength="500" value={form.comentario} onChange={handleChange}></textarea>
              {errores.comentario && <small className="error-message" style={{ display: "block" }}>{errores.comentario}</small>}
            </div>
            <button type="submit" className="btn">{editandoId ? "Guardar cambios" : "+ Agregar"}</button>{" "}
            {editandoId && <button type="button" className="btn btn--dark" onClick={limpiar}>Cancelar</button>}
          </form>
        )}

        <div style={{ overflowX: "auto" }}>
          <table className="admin-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>Producto</th>
                <th>Autor</th>
                <th>Calificación</th>
                <th>Comentario</th>
                <th>Fecha</th>
                {esAdmin && <th>Acciones</th>}
              </tr>
            </thead>
            <tbody>
              {resenas.length === 0 ? (
                <tr><td colSpan="7">No hay reseñas.</td></tr>
              ) : (
                resenas.map((r) => (
                  <tr key={r.id}>
                    <td>{r.id}</td>
                    <td>{r.productoNombre}</td>
                    <td>{r.usuarioNombre}</td>
                    <td>{"★".repeat(r.calificacion)}</td>
                    <td>{r.comentario}</td>
                    <td>{fechaLegible(r.fecha)}</td>
                    {esAdmin && (
                      <td>
                        <button className="btn btn-secondary btn-small me-2" onClick={() => editar(r)}>Editar</button>
                        <button className="btn btn-danger btn-small" onClick={() => eliminar(r)}>Eliminar</button>
                      </td>
                    )}
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </main>
    </div>
  );
}

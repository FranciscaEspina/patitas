import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { useAuth } from "../context/useAuth";
import { listarResenas, crearResena, actualizarResena, eliminarResena } from "../services/resenaService";
import { mensajeError, erroresCampos } from "../services/api";
import { fechaLegible } from "../utils/formato";

/**
 * Reseñas de un producto (CRUD desde la tienda):
 *  - Leer: cualquier visitante.
 *  - Crear: usuario con sesión (una reseña por producto).
 *  - Editar / eliminar: el autor de la reseña (o un ADMINISTRADOR).
 */
export default function ResenasProducto({ productoId }) {
  const { usuario } = useAuth();
  const [resenas, setResenas] = useState([]);
  const [form, setForm] = useState({ calificacion: 5, comentario: "" });
  const [editandoId, setEditandoId] = useState(null);
  const [errores, setErrores] = useState({});
  const [error, setError] = useState("");

  // "recarga" se incrementa para volver a consultar la API después de publicar o editar
  const [recarga, setRecarga] = useState(0);
  const cargar = () => setRecarga((n) => n + 1);

  useEffect(() => {
    let activo = true;
    listarResenas(productoId)
      .then((lista) => {
        if (activo) setResenas(lista);
      })
      .catch((e) => {
        if (activo) setError(mensajeError(e, "No se pudieron cargar las reseñas."));
      });
    return () => {
      activo = false;
    };
  }, [productoId, recarga]);

  const promedio = resenas.length
    ? (resenas.reduce((suma, r) => suma + r.calificacion, 0) / resenas.length).toFixed(1)
    : null;

  const yaOpino = usuario && resenas.some((r) => r.usuarioId === usuario.id);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const limpiar = () => {
    setForm({ calificacion: 5, comentario: "" });
    setEditandoId(null);
    setErrores({});
  };

  const guardar = async (e) => {
    e.preventDefault();
    setError("");
    setErrores({});
    const datos = { productoId: Number(productoId), calificacion: Number(form.calificacion), comentario: form.comentario };
    try {
      if (editandoId) await actualizarResena(editandoId, datos);
      else await crearResena(datos);
      limpiar();
      cargar();
    } catch (err) {
      const campos = erroresCampos(err);
      if (Object.keys(campos).length > 0) setErrores(campos);
      else setError(mensajeError(err, "No se pudo guardar tu reseña."));
    }
  };

  const editar = (r) => {
    setEditandoId(r.id);
    setForm({ calificacion: r.calificacion, comentario: r.comentario || "" });
    setError("");
  };

  const eliminar = async (r) => {
    if (!window.confirm("¿Eliminar esta reseña?")) return;
    try {
      await eliminarResena(r.id);
      setResenas((lista) => lista.filter((x) => x.id !== r.id));
    } catch (err) {
      setError(mensajeError(err, "No se pudo eliminar la reseña."));
    }
  };

  const puedeModificar = (r) => usuario && (usuario.id === r.usuarioId || usuario.rol === "ADMINISTRADOR");

  return (
    <section style={{ marginTop: "2.5rem" }}>
      <h2>Reseñas {promedio && <small>· {promedio} ★ ({resenas.length})</small>}</h2>
      {error && <div className="alert alert-danger">{error}</div>}

      {resenas.length === 0 && <p>Aún no hay reseñas para este producto.</p>}
      {resenas.map((r) => (
        <article key={r.id} className="orden-card" style={{ marginBottom: ".75rem" }}>
          <header className="orden-card__head">
            <div>
              <strong>{r.usuarioNombre}</strong>
              <small>{fechaLegible(r.fecha)}</small>
            </div>
            <span>{"★".repeat(r.calificacion)}{"☆".repeat(5 - r.calificacion)}</span>
          </header>
          {r.comentario && <p style={{ margin: 0 }}>{r.comentario}</p>}
          {puedeModificar(r) && (
            <div style={{ display: "flex", gap: ".5rem" }}>
              <button className="btn btn-secondary btn-small" onClick={() => editar(r)}>Editar</button>
              <button className="btn btn-danger btn-small" onClick={() => eliminar(r)}>Eliminar</button>
            </div>
          )}
        </article>
      ))}

      {!usuario && (
        <p>
          <Link to="/login">Inicia sesión</Link> para dejar tu reseña.
        </p>
      )}

      {usuario && (!yaOpino || editandoId) && (
        <form onSubmit={guardar} noValidate className="form-box" style={{ maxWidth: "520px" }}>
          <h3>{editandoId ? "Editar tu reseña" : "Deja tu reseña"}</h3>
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
          <button type="submit" className="btn">{editandoId ? "Guardar cambios" : "Publicar reseña"}</button>{" "}
          {editandoId && <button type="button" className="btn btn--dark" onClick={limpiar}>Cancelar</button>}
        </form>
      )}
    </section>
  );
}

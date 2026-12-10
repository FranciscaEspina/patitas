import { useEffect, useState } from "react";
import { useAuth } from "../context/useAuth";
import AdminSidebar from "../admin/AdminSidebar";
import { mensajeError, erroresCampos } from "../services/api";

/**
 * Pantalla de administración reutilizable (CRUD completo de una entidad).
 * Cada entidad solo declara su configuración; la lógica (listar, crear, editar, eliminar,
 * validaciones del backend y permisos por rol) vive aquí, en un único componente.
 *
 * props:
 *  - activo:    ítem del menú lateral que se resalta
 *  - titulo:    título de la pantalla (ej: "Marcas")
 *  - singular:  nombre en singular (ej: "marca")
 *  - servicio:  { listar, crear, actualizar, eliminar }
 *  - campos:    [{ name, label, type, placeholder, maxLength, valorInicial }]
 *  - columnas:  [{ titulo, render(item) }]
 *  - avisoEliminar: texto cuando el backend responde 409 al eliminar
 */
export default function CrudAdmin({ activo, titulo, singular, servicio, campos, columnas, avisoEliminar }) {
  const { usuario } = useAuth();
  const esAdmin = usuario.rol === "ADMINISTRADOR"; // el Vendedor solo puede consultar

  const formVacio = () =>
    Object.fromEntries(campos.map((c) => [c.name, c.valorInicial !== undefined ? c.valorInicial : c.type === "checkbox" ? false : ""]));

  const [items, setItems] = useState([]);
  const [form, setForm] = useState(formVacio);
  const [editandoId, setEditandoId] = useState(null);
  const [errores, setErrores] = useState({});
  const [error, setError] = useState("");
  const [exito, setExito] = useState("");

  // "recarga" se incrementa para volver a consultar la API después de crear o editar
  const [recarga, setRecarga] = useState(0);
  const cargar = () => setRecarga((n) => n + 1);

  useEffect(() => {
    let activo = true;
    servicio
      .listar()
      .then((lista) => {
        if (activo) setItems(lista);
      })
      .catch((e) => {
        if (activo) setError(mensajeError(e, `No se pudieron cargar: ${titulo.toLowerCase()}.`));
      });
    return () => {
      activo = false;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [recarga]);

  const limpiar = () => {
    setForm(formVacio());
    setEditandoId(null);
    setErrores({});
  };

  const handleChange = (e) => {
    const valor = e.target.type === "checkbox" ? e.target.checked : e.target.value;
    setForm({ ...form, [e.target.name]: valor });
  };

  // Convierte los valores del formulario a los tipos que espera la API
  const aDatos = () =>
    Object.fromEntries(
      campos.map((c) => {
        const v = form[c.name];
        if (c.type === "number") return [c.name, v === "" || v === null ? null : Number(v)];
        return [c.name, v];
      })
    );

  const guardar = async (e) => {
    e.preventDefault();
    setError("");
    setExito("");
    setErrores({});
    try {
      if (editandoId) await servicio.actualizar(editandoId, aDatos());
      else await servicio.crear(aDatos());
      setExito(editandoId ? `${titulo.slice(0, -1)} actualizado/a.` : `Registro creado en ${titulo.toLowerCase()}.`);
      limpiar();
      cargar();
    } catch (err) {
      const campos = erroresCampos(err);
      if (Object.keys(campos).length > 0) setErrores(campos);
      else setError(mensajeError(err, `No se pudo guardar la ${singular}.`));
    }
  };

  const editar = (item) => {
    setEditandoId(item.id);
    setForm(Object.fromEntries(campos.map((c) => [c.name, item[c.name] ?? (c.type === "checkbox" ? false : "")])));
    setErrores({});
    setError("");
    setExito("");
  };

  const eliminar = async (item) => {
    if (!window.confirm(`¿Eliminar este registro (${singular} #${item.id})?`)) return;
    setError("");
    setExito("");
    try {
      await servicio.eliminar(item.id);
      setItems((lista) => lista.filter((x) => x.id !== item.id));
      setExito("Registro eliminado.");
    } catch (err) {
      setError(err.response?.status === 409 ? avisoEliminar : mensajeError(err, `No se pudo eliminar la ${singular}.`));
    }
  };

  return (
    <div className="admin-layout">
      <AdminSidebar activo={activo} />

      <main className="admin-content">
        <h1>{titulo}</h1>
        {error && <div className="alert alert-danger">{error}</div>}
        {exito && <div className="alert alert-success">{exito}</div>}

        {!esAdmin && (
          <div className="alert alert-warning">
            Estás conectado como <strong>Vendedor</strong>: solo puedes visualizar {titulo.toLowerCase()}.
          </div>
        )}

        {esAdmin && (
          <form onSubmit={guardar} noValidate className="form-box" style={{ maxWidth: "560px", marginBottom: "1.5rem" }}>
            <h3>{editandoId ? `Editar ${singular} #${editandoId}` : `Nuevo registro de ${singular}`}</h3>
            {campos.map((c) => (
              <div key={c.name} className={`form-group ${errores[c.name] ? "invalid" : ""}`}>
                {c.type === "checkbox" ? (
                  <label>
                    <input type="checkbox" name={c.name} checked={Boolean(form[c.name])} onChange={handleChange} /> {c.label}
                  </label>
                ) : (
                  <>
                    <label>{c.label}</label>
                    <input
                      type={c.type || "text"}
                      name={c.name}
                      value={form[c.name]}
                      onChange={handleChange}
                      maxLength={c.maxLength}
                      placeholder={c.placeholder}
                      min={c.type === "number" ? 0 : undefined}
                    />
                  </>
                )}
                {errores[c.name] && <small className="error-message" style={{ display: "block" }}>{errores[c.name]}</small>}
              </div>
            ))}
            <button type="submit" className="btn">{editandoId ? "Guardar cambios" : "+ Agregar"}</button>{" "}
            {editandoId && (
              <button type="button" className="btn btn--dark" onClick={limpiar}>Cancelar</button>
            )}
          </form>
        )}

        <div style={{ overflowX: "auto" }}>
          <table className="admin-table">
            <thead>
              <tr>
                <th>ID</th>
                {columnas.map((c) => <th key={c.titulo}>{c.titulo}</th>)}
                {esAdmin && <th>Acciones</th>}
              </tr>
            </thead>
            <tbody>
              {items.length === 0 ? (
                <tr><td colSpan={columnas.length + 2}>No hay registros.</td></tr>
              ) : (
                items.map((item) => (
                  <tr key={item.id}>
                    <td>{item.id}</td>
                    {columnas.map((c) => <td key={c.titulo}>{c.render(item)}</td>)}
                    {esAdmin && (
                      <td>
                        <button className="btn btn-secondary btn-small me-2" onClick={() => editar(item)}>Editar</button>
                        <button className="btn btn-danger btn-small" onClick={() => eliminar(item)}>Eliminar</button>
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

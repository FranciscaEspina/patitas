import { useEffect, useMemo, useState } from "react";
import AdminSidebar from "./AdminSidebar";
import OrdenCard from "../components/OrdenCard";
import { useAuth } from "../context/useAuth";
import { listarOrdenes, actualizarOrden, eliminarOrden } from "../services/ordenService";
import { mensajeError } from "../services/api";
import { clp } from "../utils/formato";

const ESTADOS = ["PAGADA", "PREPARANDO", "ENVIADA", "ENTREGADA", "CANCELADA"];

// Acciones sobre una orden: cambiar estado (ADMINISTRADOR y VENDEDOR) y eliminar (solo ADMINISTRADOR)
function AccionesOrden({ orden, esAdmin, alActualizar, alEliminar, alError }) {
  const [estado, setEstado] = useState(orden.estado);

  const guardar = async () => {
    try {
      const actualizada = await actualizarOrden(orden.id, {
        estado,
        calle: orden.calle,
        departamento: orden.departamento,
        region: orden.region,
        comuna: orden.comuna,
        indicaciones: orden.indicaciones,
      });
      alActualizar(actualizada);
    } catch (e) {
      alError(mensajeError(e, "No se pudo actualizar la orden."));
      setEstado(orden.estado);
    }
  };

  const eliminar = async () => {
    if (!window.confirm(`¿Eliminar la orden ${orden.numero}?`)) return;
    try {
      await eliminarOrden(orden.id);
      alEliminar(orden.id);
    } catch (e) {
      alError(mensajeError(e, "No se pudo eliminar la orden."));
    }
  };

  const cancelada = orden.estado === "CANCELADA";

  return (
    <div style={{ display: "flex", gap: ".5rem", alignItems: "center", flexWrap: "wrap", marginTop: ".5rem" }}>
      <select value={estado} onChange={(e) => setEstado(e.target.value)} disabled={cancelada}>
        {ESTADOS.map((e) => <option key={e} value={e}>{e}</option>)}
      </select>
      <button className="btn btn-secondary btn-small" onClick={guardar} disabled={cancelada || estado === orden.estado}>
        Guardar estado
      </button>
      {esAdmin && <button className="btn btn-danger btn-small" onClick={eliminar}>Eliminar</button>}
    </div>
  );
}

export default function AdminOrdenes() {
  const { usuario } = useAuth();
  const esAdmin = usuario.rol === "ADMINISTRADOR";
  const [ordenes, setOrdenes] = useState([]);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState("");
  const [busqueda, setBusqueda] = useState("");

  useEffect(() => {
    let activo = true;
    listarOrdenes()
      .then((lista) => {
        if (activo) setOrdenes(lista);
      })
      .catch((e) => {
        if (activo) setError(mensajeError(e, "No se pudieron cargar las órdenes."));
      })
      .finally(() => {
        if (activo) setCargando(false);
      });
    return () => {
      activo = false;
    };
  }, []);

  const visibles = useMemo(() => {
    const t = busqueda.trim().toLowerCase();
    if (!t) return ordenes;
    return ordenes.filter((o) =>
      [o.numero, o.nombre, o.apellidos, o.correo].some((v) => v?.toLowerCase().includes(t))
    );
  }, [ordenes, busqueda]);

  const ventas = visibles.reduce((suma, o) => suma + o.total, 0);

  return (
    <div className="admin-layout">
      <AdminSidebar activo="ordenes" />

      <main className="admin-content">
        <h1>Órdenes</h1>
        {error && <div className="alert alert-danger">{error}</div>}

        <div className="admin-resumen">
          <div className="alert alert-primary">
            <strong>{visibles.length}</strong> órdenes
          </div>
          <div className="alert alert-success">
            Ventas: <strong>{clp(ventas)}</strong>
          </div>
        </div>

        <div className="form-group" style={{ maxWidth: "420px" }}>
          <input
            type="search"
            placeholder="Buscar por número, cliente o correo…"
            value={busqueda}
            onChange={(e) => setBusqueda(e.target.value)}
          />
        </div>

        {cargando ? (
          <p>Cargando órdenes…</p>
        ) : visibles.length === 0 ? (
          <p>No hay órdenes para mostrar.</p>
        ) : (
          <div className="orden-grid">
            {visibles.map((o) => (
              <div key={`${o.id}-${o.estado}`}>
                <OrdenCard orden={o} mostrarCliente />
                <AccionesOrden
                  orden={o}
                  esAdmin={esAdmin}
                  alActualizar={(nueva) => setOrdenes((lista) => lista.map((x) => (x.id === nueva.id ? nueva : x)))}
                  alEliminar={(id) => setOrdenes((lista) => lista.filter((x) => x.id !== id))}
                  alError={setError}
                />
              </div>
            ))}
          </div>
        )}
      </main>
    </div>
  );
}

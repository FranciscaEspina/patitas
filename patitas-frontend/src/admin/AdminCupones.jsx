import CrudAdmin from "../components/CrudAdmin";
import { listarCupones, crearCupon, actualizarCupon, eliminarCupon } from "../services/cuponService";

export default function AdminCupones() {
  return (
    <CrudAdmin
      activo="cupones"
      titulo="Cupones"
      singular="cupón"
      servicio={{ listar: listarCupones, crear: crearCupon, actualizar: actualizarCupon, eliminar: eliminarCupon }}
      campos={[
        { name: "codigo", label: "Código", maxLength: 30, placeholder: "Ej: PATITAS20" },
        { name: "descuento", label: "Descuento (%)", type: "number", placeholder: "1 a 90" },
        { name: "fechaExpiracion", label: "Fecha de expiración (opcional)", type: "date" },
        { name: "usosMaximos", label: "Usos máximos (0 = ilimitado)", type: "number", valorInicial: 0 },
        { name: "activo", label: "Cupón activo", type: "checkbox", valorInicial: true },
      ]}
      columnas={[
        { titulo: "Código", render: (c) => c.codigo },
        { titulo: "Descuento", render: (c) => `${c.descuento}%` },
        { titulo: "Expira", render: (c) => c.fechaExpiracion || "Sin vencimiento" },
        { titulo: "Usos", render: (c) => `${c.usosActuales}${c.usosMaximos > 0 ? ` / ${c.usosMaximos}` : ""}` },
        { titulo: "Estado", render: (c) => (c.activo ? "Activo" : "Inactivo") },
      ]}
      avisoEliminar="No se puede eliminar este cupón."
    />
  );
}

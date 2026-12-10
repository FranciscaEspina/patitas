import CrudAdmin from "../components/CrudAdmin";
import { listarProveedores, crearProveedor, actualizarProveedor, eliminarProveedor } from "../services/proveedorService";

export default function AdminProveedores() {
  return (
    <CrudAdmin
      activo="proveedores"
      titulo="Proveedores"
      singular="proveedor"
      servicio={{ listar: listarProveedores, crear: crearProveedor, actualizar: actualizarProveedor, eliminar: eliminarProveedor }}
      campos={[
        { name: "nombre", label: "Nombre o razón social", maxLength: 100 },
        { name: "rut", label: "RUT (formato 12345678-9)", maxLength: 12, placeholder: "76123456-7" },
        { name: "correo", label: "Correo", type: "email", maxLength: 100 },
        { name: "telefono", label: "Teléfono", maxLength: 20, placeholder: "+56 2 2345 6789" },
        { name: "direccion", label: "Dirección", maxLength: 200 },
      ]}
      columnas={[
        { titulo: "Nombre", render: (p) => p.nombre },
        { titulo: "RUT", render: (p) => p.rut },
        { titulo: "Correo", render: (p) => p.correo },
        { titulo: "Teléfono", render: (p) => p.telefono },
      ]}
      avisoEliminar="No se puede eliminar: el proveedor tiene productos asociados."
    />
  );
}

import CrudAdmin from "../components/CrudAdmin";
import { listarMarcas, crearMarca, actualizarMarca, eliminarMarca } from "../services/marcaService";

export default function AdminMarcas() {
  return (
    <CrudAdmin
      activo="marcas"
      titulo="Marcas"
      singular="marca"
      servicio={{ listar: listarMarcas, crear: crearMarca, actualizar: actualizarMarca, eliminar: eliminarMarca }}
      campos={[
        { name: "nombre", label: "Nombre", maxLength: 100, placeholder: "Ej: Can Premium" },
        { name: "paisOrigen", label: "País de origen", maxLength: 80, placeholder: "Ej: Chile" },
      ]}
      columnas={[
        { titulo: "Nombre", render: (m) => m.nombre },
        { titulo: "País de origen", render: (m) => m.paisOrigen },
      ]}
      avisoEliminar="No se puede eliminar: la marca tiene productos asociados."
    />
  );
}

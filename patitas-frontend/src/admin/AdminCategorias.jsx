import CrudAdmin from "../components/CrudAdmin";
import { listarCategorias, crearCategoria, actualizarCategoria, eliminarCategoria } from "../services/categoriaService";

export default function AdminCategorias() {
  return (
    <CrudAdmin
      activo="categorias"
      titulo="Categorías"
      singular="categoría"
      servicio={{ listar: listarCategorias, crear: crearCategoria, actualizar: actualizarCategoria, eliminar: eliminarCategoria }}
      campos={[
        { name: "nombre", label: "Nombre", maxLength: 100, placeholder: "Ej: Alimentos" },
        { name: "descripcion", label: "Descripción", maxLength: 255 },
      ]}
      columnas={[
        { titulo: "Nombre", render: (c) => c.nombre },
        { titulo: "Descripción", render: (c) => c.descripcion },
      ]}
      avisoEliminar="No se puede eliminar: la categoría tiene productos asociados."
    />
  );
}

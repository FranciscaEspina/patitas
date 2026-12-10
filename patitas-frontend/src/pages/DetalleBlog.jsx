import { useParams, Link } from "react-router-dom";
import { manejarErrorImagen } from "../data/productos";

const articulosBlog = {
  "1": {
    tag: "Consejo #1",
    titulo: "Cómo elegir el alimento ideal para tu perro",
    lectura: "5 min de lectura",
    categoria: "Alimentación",
    imagen: "/img/blog1.svg",
    alt: "Alimento para perros",
    parrafos: [
      "Elegir el alimento de tu perro es una de las decisiones más importantes para su salud. No todos los perros necesitan lo mismo: un cachorro requiere más proteínas y calorías para crecer, mientras que un perro adulto o senior necesita fórmulas más equilibradas.",
      "El tamaño también importa. Las razas pequeñas suelen preferir croquetas pequeñas y energéticas, y las razas grandes se benefician de fórmulas que cuidan las articulaciones. Además, considera su nivel de actividad: un perro que corre a diario gasta más energía que uno de departamento.",
      "Lee siempre la etiqueta: el primer ingrediente debería ser una fuente de proteína real, como pollo o carne. Y ante cualquier duda, consulta con tu veterinario antes de cambiar la dieta."
    ]
  },
  "2": {
    tag: "Consejo #2",
    titulo: "5 juguetes que mantienen activo a tu gato",
    lectura: "4 min de lectura",
    categoria: "Juego y bienestar",
    imagen: "/img/blog2.svg",
    alt: "Gato jugando",
    parrafos: [
      "Los gatos necesitan jugar todos los días: es su forma de ejercitarse, liberar estrés y mantener vivo su instinto de caza. Un gato aburrido puede volverse destructivo o ganar peso con facilidad.",
      "Los favoritos suelen ser las cañas con plumas, las pelotas livianas, los túneles de tela, los ratones de felpa y, por supuesto, los rascadores con varios niveles, que además cuidan tus muebles.",
      "Una buena idea es rotar los juguetes cada semana para que siempre parezcan nuevos. Dedicarle 10 a 15 minutos de juego al día marca una gran diferencia en su bienestar."
    ]
  }
};

export default function DetalleBlog() {
  const { id } = useParams();
  const post = articulosBlog[id];

  if (!post) {
    return (
      <main className="section container">
        <p>Artículo no encontrado.</p>
        <Link to="/blogs" className="btn btn--dark">Volver a Blogs</Link>
      </main>
    );
  }

  return (
    <main>
      <section className="section">
        <div className="container" style={{ maxWidth: "760px" }}>
          <p className="breadcrumb">
            <Link to="/">Home</Link> / <Link to="/blogs">Blogs</Link> / {post.tag}
          </p>

          <div className="post-hero">
            <img
              src={post.imagen}
              alt={post.alt}
              width="760"
              height="320"
              onError={manejarErrorImagen}
            />
          </div>

          <span className="tag">{post.tag}</span>
          <h1>{post.titulo}</h1>
          <div className="post-meta">
            <span>{post.lectura}</span>
            <span>{post.categoria}</span>
          </div>

          <div className="post-body">
            {post.parrafos.map((texto, idx) => (
              <p key={idx}>{texto}</p>
            ))}
          </div>

          <Link to="/blogs" className="btn btn--dark mt-3">
            ← Volver a Blogs
          </Link>
        </div>
      </section>
    </main>
  );
}
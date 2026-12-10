import { Link } from "react-router-dom";
import { manejarErrorImagen } from "../data/productos";

export default function Blogs() {
  return (
    <main>
      <section className="section">
        <div className="container">
          <div className="section-head">
            <div>
              <h1>Noticias importantes</h1>
              <p>Consejos, datos curiosos y novedades del mundo de las mascotas.</p>
            </div>
          </div>

          <div className="blog-grid">
            <article className="blog-card">
              <img
                src="/img/blog-thumb1.svg"
                alt="Alimentación de perros"
                width="200"
                height="200"
                onError={manejarErrorImagen}
              />
              <div>
                <span className="tag">Consejo #1</span>
                <h3>Cómo elegir el alimento ideal para tu perro</h3>
                <p>Edad, tamaño y nivel de actividad: tres claves simples para escoger el alimento que tu perro necesita.</p>
                <Link to="/blog/1" className="btn btn--dark">Leer artículo</Link>
              </div>
            </article>

            <article className="blog-card">
              <img
                src="/img/blog-thumb2.svg"
                alt="Gato jugando"
                width="200"
                height="200"
                onError={manejarErrorImagen}
              />
              <div>
                <span className="tag">Consejo #2</span>
                <h3>5 juguetes que mantienen activo a tu gato</h3>
                <p>Rascadores, pelotas y juegos de caza: ideas para que tu gato se mantenga feliz y en movimiento.</p>
                <Link to="/blog/2" className="btn btn--dark">Leer artículo</Link>
              </div>
            </article>
          </div>
        </div>
      </section>
    </main>
  );
}
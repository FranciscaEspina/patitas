import { Link } from "react-router-dom";
import { limpiarRutaImagen, manejarErrorImagen } from "../data/productos";
import useProductos from "../hooks/useProductos";

export default function Home({ setCarrito, carrito }) {
  const { productos, cargando, error } = useProductos();
  const destacados = productos.slice(0, 4);

  const agregarAlCarrito = (producto) => {
    const existe = carrito.find((item) => item.id === producto.id);
    if (existe) {
      setCarrito(
        carrito.map((item) =>
          item.id === producto.id ? { ...item, cantidad: item.cantidad + 1 } : item
        )
      );
    } else {
      setCarrito([...carrito, { ...producto, imagen: limpiarRutaImagen(producto.imagen), cantidad: 1 }]);
    }
  };

  return (
    <main>
      <section className="hero">
        <div className="container">
          <div className="hero-copy">
            <span className="hero-eyebrow">Todo para tu mejor amigo</span>
            <h1>Mascotas felices, dueños tranquilos.</h1>
            <p>Alimento, juguetes y accesorios para perros y gatos. Compras online y lo recibes en la puerta de tu casa.</p>
            <div className="hero-actions">
              <Link to="/productos" className="btn">Ver productos</Link>
              <Link to="/nosotros" className="btn btn--ghost">Conócenos</Link>
            </div>
          </div>
          <div className="hero-art">
            <img src="/img/hero.svg" alt="Perro y gato felices" width="480" height="380" onError={manejarErrorImagen} />
          </div>
        </div>
      </section>

      <section className="section">
        <div className="container">
          <div className="section-head">
            <div>
              <h2>Los favoritos de las mascotas</h2>
              <p>Lo que más piden nuestros clientes para sus regalones.</p>
            </div>
            <Link to="/productos" className="btn btn--dark">Ver todos los productos</Link>
          </div>

          {error && <div className="alert alert-danger">{error}</div>}
          {cargando && <p>Cargando productos…</p>}
          <div className="product-grid">
            {destacados.map((producto) => (
              <article className="product-card" key={producto.id}>
                <img
                  src={limpiarRutaImagen(producto.imagen)}
                  alt={producto.nombre}
                  width="200"
                  height="150"
                  onError={manejarErrorImagen}
                />
                <p className="product-name">{producto.nombre}</p>
                <div className="product-row">
                  <span className="product-price">${producto.precio.toLocaleString("es-CL")}</span>
                  <button
                    className="add-btn"
                    type="button"
                    onClick={() => agregarAlCarrito(producto)}
                  >
                    Añadir
                  </button>
                </div>
              </article>
            ))}
          </div>
        </div>
      </section>

      <div className="strip">
        <div className="container">
          <h3>¿Se acabó el alimento?</h3>
          <p>Pide hoy y recíbelo en tu casa — sin filas ni bolsas pesadas.</p>
        </div>
      </div>
    </main>
  );
}
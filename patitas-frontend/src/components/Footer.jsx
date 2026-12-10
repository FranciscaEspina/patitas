import { Link } from "react-router-dom";

export default function Footer() {
  return (
    <footer className="site-footer">
      <div className="container">
        <div className="footer-grid">
          <div>
            <p className="logo">Patitas<span>Felices</span></p>
            <p>Todo para el bienestar de perros y gatos, con despacho a tu puerta.</p>
          </div>
          <div>
            <h4>Categorías</h4>
            <ul>
              <li><Link to="/categorias">Alimentos</Link></li>
              <li><Link to="/categorias">Juguetes</Link></li>
              <li><Link to="/categorias">Accesorios</Link></li>
            </ul>
          </div>
          <div>
            <h4>Sitio</h4>
            <ul>
              <li><Link to="/nosotros">Nosotros</Link></li>
              <li><Link to="/blogs">Blogs</Link></li>
              <li><Link to="/contacto">Contacto</Link></li>
            </ul>
          </div>
          <div>
            <h4>Mantente al tanto</h4>
            <p>Recibe promociones y novedades para tu mascota.</p>
            <form className="newsletter-form" onSubmit={(e) => e.preventDefault()}>
              <input type="email" placeholder="tu@correo.com" required />
              <button type="submit" className="btn">Suscribirme</button>
            </form>
          </div>
        </div>
        <div className="footer-bottom">
          <span>© 2026 Patitas Felices — Tienda de mascotas.</span>
        </div>
      </div>
    </footer>
  );
}
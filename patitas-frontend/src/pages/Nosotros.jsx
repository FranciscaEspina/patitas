export default function Nosotros() {
  return (
    <main>
      <section className="section">
        <div className="container">
          <div className="section-head">
            <div>
              <h1>Nuestra historia</h1>
              <p>De una tienda de barrio a una tienda online — con el mismo cariño por las mascotas.</p>
            </div>
          </div>

          <p>Patitas Felices nació de una idea simple: cuidar a una mascota no debería ser complicado ni caro. Empezamos vendiendo alimento a granel en un pequeño local de barrio, y con el tiempo sumamos juguetes, accesorios y productos de higiene para perros y gatos.</p>
          <p>Hoy seguimos con la misma filosofía: productos de calidad, precios justos y atención cercana. Esta tienda online es nuestra forma de llegar a más familias que quieren lo mejor para sus regalones, sin salir de casa.</p>
        </div>
      </section>

      <section className="section" style={{ paddingTop: 0 }}>
        <div className="container">
          <div className="section-head">
            <div>
              <h2>El equipo detrás de esto</h2>
            </div>
          </div>

          <div className="team-grid">
            <div className="team-card">
              <img src="/img/meli.jpeg" alt="Foto Meli" />
              <p className="team-role">Melissa Vergara</p>
            </div>
            <div className="team-card">
              <img src="/img/Jean.PNG" alt="Foto Jean" />
              <p className="team-role">Jean Indey</p>
            </div>
            <div className="team-card">
              <img src="/img/panchi.PNG" alt="Foto Fran" />
              <p className="team-role">Francisca Espina</p>
            </div>
          </div>
        </div>
      </section>
    </main>
  );
}
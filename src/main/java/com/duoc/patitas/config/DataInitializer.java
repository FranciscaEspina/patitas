package com.duoc.patitas.config;

import com.duoc.patitas.entity.Categoria;
import com.duoc.patitas.entity.Cupon;
import com.duoc.patitas.entity.DetalleOrden;
import com.duoc.patitas.entity.Marca;
import com.duoc.patitas.entity.Orden;
import com.duoc.patitas.entity.Producto;
import com.duoc.patitas.entity.Proveedor;
import com.duoc.patitas.entity.Resena;
import com.duoc.patitas.entity.Rol;
import com.duoc.patitas.entity.Usuario;
import com.duoc.patitas.repository.CategoriaRepository;
import com.duoc.patitas.repository.CuponRepository;
import com.duoc.patitas.repository.MarcaRepository;
import com.duoc.patitas.repository.OrdenRepository;
import com.duoc.patitas.repository.ProductoRepository;
import com.duoc.patitas.repository.ProveedorRepository;
import com.duoc.patitas.repository.ResenaRepository;
import com.duoc.patitas.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Carga datos iniciales la primera vez que se crea la base de datos, para que las 8 tablas
 * (USUARIOS, CATEGORIAS, MARCAS, PROVEEDORES, PRODUCTOS, CUPONES, ORDENES, RESENAS) tengan registros visibles en H2.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final MarcaRepository marcaRepository;
    private final ProveedorRepository proveedorRepository;
    private final ProductoRepository productoRepository;
    private final CuponRepository cuponRepository;
    private final OrdenRepository ordenRepository;
    private final ResenaRepository resenaRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepository, CategoriaRepository categoriaRepository,
                           MarcaRepository marcaRepository, ProveedorRepository proveedorRepository,
                           ProductoRepository productoRepository, CuponRepository cuponRepository,
                           OrdenRepository ordenRepository, ResenaRepository resenaRepository,
                           PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.marcaRepository = marcaRepository;
        this.proveedorRepository = proveedorRepository;
        this.productoRepository = productoRepository;
        this.cuponRepository = cuponRepository;
        this.ordenRepository = ordenRepository;
        this.resenaRepository = resenaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            return; // la base ya tiene datos
        }

        // 1) Usuarios
        Usuario admin = crearUsuario("11111111K", "Admin", "Sistema", "admin@duoc.cl", "admin123", Rol.ADMINISTRADOR);
        crearUsuario("22222222K", "Vendedor", "Demo", "vendedor@duoc.cl", "vend123", Rol.VENDEDOR);
        Usuario cliente = crearUsuario("33333333K", "Cliente", "Demo", "cliente@duoc.cl", "cli123", Rol.CLIENTE);

        // 2) Categorías
        Categoria alimentos = categoriaRepository.save(categoria("Alimentos", "Alimento seco y húmedo para perros y gatos"));
        Categoria juguetes = categoriaRepository.save(categoria("Juguetes", "Juguetes y entretención para mascotas"));
        Categoria accesorios = categoriaRepository.save(categoria("Accesorios", "Collares, correas, camas y transportadores"));
        categoriaRepository.save(categoria("Higiene y salud", "Shampoo, antiparasitarios y cuidado diario"));

        // 3) Marcas
        Marca canPremium = marcaRepository.save(marca("Can Premium", "Chile"));
        Marca michiGold = marcaRepository.save(marca("Michi Gold", "Argentina"));
        Marca petFun = marcaRepository.save(marca("Pet Fun", "Estados Unidos"));
        Marca aquaPets = marcaRepository.save(marca("Aqua Pets", "Chile"));

        // 4) Proveedores
        Proveedor distribuidora = proveedorRepository.save(proveedor("Distribuidora Andes SpA", "76123456-7",
                "ventas@andes.cl", "+56 2 2345 6789", "Av. Industrial 1234, Santiago"));
        Proveedor importadora = proveedorRepository.save(proveedor("Importadora Mascotas Sur Ltda.", "77234567-8",
                "contacto@mascotassur.cl", "+56 41 234 5678", "Calle Comercio 456, Concepción"));
        proveedorRepository.save(proveedor("AgroPet Chile S.A.", "78345678-9",
                "pedidos@agropet.cl", "+56 32 345 6789", "Ruta 68 km 12, Valparaíso"));

        // 5) Productos
        Producto p1 = producto("ALI-001", "Alimento perro adulto 15kg", "Alimento seco premium para perros adultos de todas las razas.",
                32990, 40, 8, "/img/alimento-perro.svg", alimentos, canPremium, distribuidora, true, 15);
        Producto p2 = producto("ALI-002", "Alimento gato adulto 10kg", "Alimento seco con pollo y salmón para gatos adultos.",
                28990, 35, 8, "/img/alimento-gato.svg", alimentos, michiGold, distribuidora, false, 0);
        Producto p3 = producto("JUG-001", "Pelota de goma resistente", "Pelota mordedera de goma natural, ideal para perros activos.",
                4990, 60, 10, "/img/pelota.svg", juguetes, petFun, importadora, false, 0);
        Producto p4 = producto("JUG-002", "Rascador torre para gatos", "Torre con plataformas y poste de sisal para gatos.",
                39990, 12, 4, "/img/rascador.svg", juguetes, michiGold, importadora, true, 20);
        Producto p5 = producto("ACC-001", "Collar ajustable con correa", "Collar y correa de nylon reforzado, tallas S a L.",
                9990, 50, 10, "/img/collar.svg", accesorios, petFun, importadora, false, 0);
        Producto p6 = producto("ACC-002", "Cama acolchada mediana", "Cama suave y lavable para perros y gatos medianos.",
                18990, 5, 5, "/img/cama.svg", accesorios, aquaPets, distribuidora, false, 0); // stock crítico a propósito
        productoRepository.save(p1); productoRepository.save(p2); productoRepository.save(p3);
        productoRepository.save(p4); productoRepository.save(p5); productoRepository.save(p6);

        // 6) Cupones
        cuponRepository.save(cupon("BIENVENIDA10", 10, true, null, 0));
        cuponRepository.save(cupon("PATITAS20", 20, true, "2030-12-31", 100));
        cuponRepository.save(cupon("VERANO15", 15, false, "2025-03-01", 50));

        // 7) Orden de ejemplo con su detalle (cliente demo)
        Orden orden = new Orden();
        orden.setNumero("PF-100001");
        orden.setFecha(LocalDateTime.now().minusDays(2));
        orden.setEstado("ENTREGADA");
        orden.setUsuario(cliente);
        orden.setNombre("Cliente"); orden.setApellidos("Demo"); orden.setCorreo("cliente@duoc.cl");
        orden.setCalle("Av. Los Aromos 123"); orden.setDepartamento("45");
        orden.setRegion("Región Metropolitana de Santiago"); orden.setComuna("Puente Alto");
        orden.setIndicaciones("Dejar en conserjería");
        int sub = agregarDetalle(orden, p3, 2) + agregarDetalle(orden, p5, 1);
        orden.setSubtotal(sub);
        orden.setDescuentoCupon(0);
        orden.setTotal(sub);
        ordenRepository.save(orden);

        // 8) Reseñas
        resenaRepository.save(resena(p1, cliente, 5, "A mi perro le encantó, excelente calidad."));
        resenaRepository.save(resena(p3, admin, 4, "Muy resistente, aunque un poco pequeña para razas grandes."));
    }

    // ---------- helpers ----------
    private Usuario crearUsuario(String run, String nombre, String apellidos, String correo, String password, Rol rol) {
        Usuario u = new Usuario();
        u.setRun(run);
        u.setNombre(nombre);
        u.setApellidos(apellidos);
        u.setCorreo(correo);
        u.setContrasena(passwordEncoder.encode(password));
        u.setRol(rol);
        return usuarioRepository.save(u);
    }

    private Categoria categoria(String nombre, String descripcion) {
        Categoria c = new Categoria();
        c.setNombre(nombre);
        c.setDescripcion(descripcion);
        return c;
    }

    private Marca marca(String nombre, String pais) {
        Marca m = new Marca();
        m.setNombre(nombre);
        m.setPaisOrigen(pais);
        return m;
    }

    private Proveedor proveedor(String nombre, String rut, String correo, String telefono, String direccion) {
        Proveedor p = new Proveedor();
        p.setNombre(nombre);
        p.setRut(rut);
        p.setCorreo(correo);
        p.setTelefono(telefono);
        p.setDireccion(direccion);
        return p;
    }

    private Producto producto(String codigo, String nombre, String descripcion, int precio, int stock, int stockCritico,
                              String imagen, Categoria categoria, Marca marca, Proveedor proveedor,
                              boolean oferta, int descuento) {
        Producto p = new Producto();
        p.setCodigo(codigo);
        p.setNombre(nombre);
        p.setDescripcion(descripcion);
        p.setPrecio(precio);
        p.setStock(stock);
        p.setStockCritico(stockCritico);
        p.setImagen(imagen);
        p.setCategoria(categoria);
        p.setMarca(marca);
        p.setProveedor(proveedor);
        p.setEnOferta(oferta);
        p.setDescuento(descuento);
        return p;
    }

    private Cupon cupon(String codigo, int descuento, boolean activo, String expiracion, int usosMaximos) {
        Cupon c = new Cupon();
        c.setCodigo(codigo);
        c.setDescuento(descuento);
        c.setActivo(activo);
        c.setFechaExpiracion(expiracion);
        c.setUsosMaximos(usosMaximos);
        c.setUsosActuales(0);
        return c;
    }

    private int agregarDetalle(Orden orden, Producto p, int cantidad) {
        DetalleOrden d = new DetalleOrden();
        d.setOrden(orden);
        d.setProducto(p);
        d.setNombreProducto(p.getNombre());
        d.setPrecioUnitario(p.precioConDescuento());
        d.setCantidad(cantidad);
        d.setSubtotal(p.precioConDescuento() * cantidad);
        orden.getDetalles().add(d);
        return d.getSubtotal();
    }

    private Resena resena(Producto producto, Usuario usuario, int calificacion, String comentario) {
        Resena r = new Resena();
        r.setProducto(producto);
        r.setUsuario(usuario);
        r.setCalificacion(calificacion);
        r.setComentario(comentario);
        r.setFecha(LocalDateTime.now().minusDays(1));
        return r;
    }
}

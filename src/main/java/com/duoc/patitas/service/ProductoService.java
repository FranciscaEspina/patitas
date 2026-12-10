package com.duoc.patitas.service;

import com.duoc.patitas.dto.ProductoDto;
import com.duoc.patitas.entity.Categoria;
import com.duoc.patitas.entity.Marca;
import com.duoc.patitas.entity.Producto;
import com.duoc.patitas.entity.Proveedor;
import com.duoc.patitas.repository.CategoriaRepository;
import com.duoc.patitas.repository.MarcaRepository;
import com.duoc.patitas.repository.ProductoRepository;
import com.duoc.patitas.repository.ProveedorRepository;
import com.duoc.patitas.repository.ResenaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final MarcaRepository marcaRepository;
    private final ProveedorRepository proveedorRepository;
    private final ResenaRepository resenaRepository;

    public ProductoService(ProductoRepository productoRepository, CategoriaRepository categoriaRepository,
                           MarcaRepository marcaRepository, ProveedorRepository proveedorRepository,
                           ResenaRepository resenaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.marcaRepository = marcaRepository;
        this.proveedorRepository = proveedorRepository;
        this.resenaRepository = resenaRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductoDto> listar(Long categoriaId, Long marcaId, Boolean enOferta) {
        return productoRepository.findAll().stream()
                .filter(p -> categoriaId == null || p.getCategoria().getId().equals(categoriaId))
                .filter(p -> marcaId == null || p.getMarca().getId().equals(marcaId))
                .filter(p -> enOferta == null || Boolean.TRUE.equals(p.getEnOferta()) == enOferta)
                .map(ProductoDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductoDto> listarCriticos() {
        return productoRepository.findCriticos().stream().map(ProductoDto::from).toList();
    }

    @Transactional(readOnly = true)
    public ProductoDto obtener(Long id) {
        return ProductoDto.from(buscar(id));
    }

    @Transactional
    public ProductoDto crear(ProductoDto dto) {
        if (productoRepository.existsByCodigo(dto.codigo())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un producto con ese código");
        }
        Producto producto = new Producto();
        aplicar(producto, dto);
        return ProductoDto.from(productoRepository.save(producto));
    }

    @Transactional
    public ProductoDto actualizar(Long id, ProductoDto dto) {
        Producto producto = buscar(id);
        if (productoRepository.existsByCodigoAndIdNot(dto.codigo(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un producto con ese código");
        }
        aplicar(producto, dto);
        return ProductoDto.from(productoRepository.save(producto));
    }

    @Transactional
    public void eliminar(Long id) {
        Producto producto = buscar(id);
        resenaRepository.deleteByProducto(producto);   // las reseñas dependen del producto
        productoRepository.delete(producto);
        productoRepository.flush();                    // si tiene ventas asociadas, falla aquí con 409
    }

    private void aplicar(Producto p, ProductoDto dto) {
        Categoria categoria = categoriaRepository.findById(dto.categoriaId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.BAD_REQUEST, "La categoría indicada no existe"));
        Marca marca = marcaRepository.findById(dto.marcaId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.BAD_REQUEST, "La marca indicada no existe"));
        Proveedor proveedor = proveedorRepository.findById(dto.proveedorId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.BAD_REQUEST, "El proveedor indicado no existe"));
        p.setCodigo(dto.codigo().trim());
        p.setNombre(dto.nombre().trim());
        p.setDescripcion(dto.descripcion());
        p.setPrecio(dto.precio());
        p.setStock(dto.stock());
        p.setStockCritico(dto.stockCritico());
        p.setImagen(dto.imagen());
        p.setEnOferta(Boolean.TRUE.equals(dto.enOferta()));
        p.setDescuento(dto.descuento() == null ? 0 : dto.descuento());
        p.setCategoria(categoria);
        p.setMarca(marca);
        p.setProveedor(proveedor);
    }

    private Producto buscar(Long id) {
        return productoRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }
}

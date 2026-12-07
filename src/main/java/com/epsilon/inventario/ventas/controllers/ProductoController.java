package com.epsilon.inventario.ventas.controllers;

import com.epsilon.inventario.ventas.models.Producto;
import com.epsilon.inventario.ventas.repositories.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ProductoController {

    private final ProductoRepository productoRepository;

    /**
     * Obtiene todos los productos del catálogo.
     * GET http://localhost:8080/api/productos
     */
    @GetMapping
    public List<Producto> listarProductos() {
        return productoRepository.findAll();
    }

    /**
     * Registra un nuevo producto en el catálogo.
     * POST http://localhost:8080/api/productos/crear
     */
    @PostMapping("/crear")
    public ResponseEntity<?> crearProducto(@RequestBody Producto producto) {
        try {
            if (producto.getNombre() == null || producto.getNombre().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("El nombre del producto es obligatorio.");
            }
            Producto nuevoProducto = productoRepository.save(producto);
            return ResponseEntity.ok(nuevoProducto);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error al crear el producto: " + e.getMessage());
        }
    }
}
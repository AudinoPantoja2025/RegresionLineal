package com.regression.infrastructure.adapter.rest;

import com.regression.domain.model.Producto;
import com.regression.domain.port.inbound.ProductoUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Operaciones sobre productos (MongoDB)")
public class ProductoController {

    private final ProductoUseCase productoUseCase;

    public ProductoController(ProductoUseCase productoUseCase) {
        this.productoUseCase = productoUseCase;
    }

    @GetMapping
    @Operation(summary = "Obtener todos los productos")
    public ResponseEntity<List<Producto>> findAll() {
        return ResponseEntity.ok(productoUseCase.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener producto por ID")
    public ResponseEntity<Producto> findById(@PathVariable UUID id) {
        return productoUseCase.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear un nuevo producto")
    public ResponseEntity<Producto> create(@RequestBody Producto producto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoUseCase.save(producto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar producto por ID")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        productoUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/categoria/{categoria}")
    @Operation(summary = "Buscar productos por categoria")
    public ResponseEntity<List<Producto>> findByCategoria(@PathVariable String categoria) {
        return ResponseEntity.ok(productoUseCase.findByCategoria(categoria));
    }

    @GetMapping("/precio")
    @Operation(summary = "Buscar productos por rango de precio")
    public ResponseEntity<List<Producto>> findByPrecioBetween(
            @RequestParam Double min, @RequestParam Double max) {
        return ResponseEntity.ok(productoUseCase.findByPrecioBetween(min, max));
    }
}

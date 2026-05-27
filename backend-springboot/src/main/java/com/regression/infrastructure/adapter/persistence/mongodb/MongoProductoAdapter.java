package com.regression.infrastructure.adapter.persistence.mongodb;

import com.regression.domain.model.Producto;
import com.regression.domain.port.outbound.ProductoRepositoryPort;
import com.regression.infrastructure.adapter.persistence.mongodb.entity.ProductoEntity;
import com.regression.infrastructure.adapter.persistence.mongodb.repository.SpringDataMongoProductoRepository;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public class MongoProductoAdapter implements ProductoRepositoryPort {

    private final SpringDataMongoProductoRepository repository;

    public MongoProductoAdapter(SpringDataMongoProductoRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Producto> findAll() {
        return repository.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Producto> findById(UUID id) {
        return repository.findById(id.toString()).map(this::toDomain);
    }

    @Override
    public Producto save(Producto producto) {
        ProductoEntity entity = toEntity(producto);
        ProductoEntity saved = repository.save(entity);
        return toDomain(saved);
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id.toString());
    }

    @Override
    public List<Producto> findByCategoria(String categoria) {
        return repository.findByCategoria(categoria).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Producto> findByPrecioBetween(Double min, Double max) {
        return repository.findByPrecioBetween(min, max).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    private Producto toDomain(ProductoEntity entity) {
        Producto producto = new Producto();
        producto.setId(UUID.fromString(entity.getId()));
        producto.setCodigo(entity.getCodigo());
        producto.setNombre(entity.getNombre());
        producto.setPrecio(entity.getPrecio());
        producto.setStock(entity.getStock());
        producto.setCategoria(entity.getCategoria());
        if (entity.getFechaCreacion() != null) {
            producto.setFechaCreacion(LocalDateTime.ofInstant(entity.getFechaCreacion(), ZoneId.systemDefault()));
        }
        producto.setActivo(entity.getActivo());
        producto.setMetadata(entity.getMetadata());
        return producto;
    }

    private ProductoEntity toEntity(Producto producto) {
        ProductoEntity entity = new ProductoEntity();
        entity.setId(producto.getId().toString());
        entity.setCodigo(producto.getCodigo());
        entity.setNombre(producto.getNombre());
        entity.setPrecio(producto.getPrecio());
        entity.setStock(producto.getStock());
        entity.setCategoria(producto.getCategoria());
        if (producto.getFechaCreacion() != null) {
            entity.setFechaCreacion(producto.getFechaCreacion().atZone(ZoneId.systemDefault()).toInstant());
        }
        entity.setActivo(producto.getActivo());
        entity.setMetadata(producto.getMetadata());
        return entity;
    }
}

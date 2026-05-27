package com.regression.application.service;

import com.regression.domain.model.Producto;
import com.regression.domain.port.inbound.ProductoUseCase;
import com.regression.domain.port.outbound.ProductoRepositoryPort;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class ProductoService implements ProductoUseCase {

    private final ProductoRepositoryPort productoRepository;

    public ProductoService(ProductoRepositoryPort productoRepository) {
        this.productoRepository = productoRepository;
    }

    @Override
    public List<Producto> findAll() {
        return productoRepository.findAll();
    }

    @Override
    public Optional<Producto> findById(UUID id) {
        return productoRepository.findById(id);
    }

    @Override
    public Producto save(Producto producto) {
        return productoRepository.save(producto);
    }

    @Override
    public void deleteById(UUID id) {
        productoRepository.deleteById(id);
    }

    @Override
    public List<Producto> findByCategoria(String categoria) {
        return productoRepository.findByCategoria(categoria);
    }

    @Override
    public List<Producto> findByPrecioBetween(Double min, Double max) {
        return productoRepository.findByPrecioBetween(min, max);
    }
}

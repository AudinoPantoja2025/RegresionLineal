package com.regression.domain.port.outbound;

import com.regression.domain.model.Producto;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductoRepositoryPort {
    List<Producto> findAll();
    Optional<Producto> findById(UUID id);
    Producto save(Producto producto);
    void deleteById(UUID id);
    List<Producto> findByCategoria(String categoria);
    List<Producto> findByPrecioBetween(Double min, Double max);
}

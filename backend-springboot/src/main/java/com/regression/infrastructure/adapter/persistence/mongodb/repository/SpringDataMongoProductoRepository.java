package com.regression.infrastructure.adapter.persistence.mongodb.repository;

import com.regression.infrastructure.adapter.persistence.mongodb.entity.ProductoEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SpringDataMongoProductoRepository extends MongoRepository<ProductoEntity, String> {

    List<ProductoEntity> findByCategoria(String categoria);

    List<ProductoEntity> findByPrecioBetween(Double min, Double max);
}

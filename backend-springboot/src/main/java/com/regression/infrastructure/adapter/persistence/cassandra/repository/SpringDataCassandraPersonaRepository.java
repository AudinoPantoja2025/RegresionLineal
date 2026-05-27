package com.regression.infrastructure.adapter.persistence.cassandra.repository;

import com.regression.infrastructure.adapter.persistence.cassandra.entity.PersonaEntity;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;
import java.util.List;
import java.util.UUID;

public interface SpringDataCassandraPersonaRepository extends CassandraRepository<PersonaEntity, UUID> {

    @Query("SELECT * FROM personas WHERE rol = ?0 ALLOW FILTERING")
    List<PersonaEntity> findByRol(String rol);

    @Query("SELECT * FROM personas WHERE barrio = ?0 ALLOW FILTERING")
    List<PersonaEntity> findByBarrio(String barrio);

    @Query("SELECT * FROM personas WHERE ciudad = ?0 ALLOW FILTERING")
    List<PersonaEntity> findByCiudad(String ciudad);
}

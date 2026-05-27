package com.regression.infrastructure.adapter.persistence.cassandra;

import com.regression.domain.model.Persona;
import com.regression.domain.port.outbound.PersonaRepositoryPort;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class CassandraPersonaAdapterDisabled implements PersonaRepositoryPort {

    @Override
    public List<Persona> findAll() {
        return Collections.emptyList();
    }

    @Override
    public Optional<Persona> findById(UUID id) {
        return Optional.empty();
    }

    @Override
    public Persona save(Persona persona) {
        return persona;
    }

    @Override
    public void deleteById(UUID id) {
    }

    @Override
    public List<Persona> findByRol(String rol) {
        return Collections.emptyList();
    }

    @Override
    public List<Persona> findByBarrio(String barrio) {
        return Collections.emptyList();
    }

    @Override
    public List<Persona> findByCiudad(String ciudad) {
        return Collections.emptyList();
    }
}

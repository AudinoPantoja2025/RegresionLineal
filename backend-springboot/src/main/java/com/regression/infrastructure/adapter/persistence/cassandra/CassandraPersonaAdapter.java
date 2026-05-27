package com.regression.infrastructure.adapter.persistence.cassandra;

import com.regression.domain.model.Persona;
import com.regression.domain.port.outbound.PersonaRepositoryPort;
import com.regression.infrastructure.adapter.persistence.cassandra.entity.PersonaEntity;
import com.regression.infrastructure.adapter.persistence.cassandra.repository.SpringDataCassandraPersonaRepository;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class CassandraPersonaAdapter implements PersonaRepositoryPort {

    private final SpringDataCassandraPersonaRepository repository;

    public CassandraPersonaAdapter(SpringDataCassandraPersonaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Persona> findAll() {
        return StreamSupport.stream(repository.findAll().spliterator(), false)
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Persona> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public Persona save(Persona persona) {
        PersonaEntity entity = toEntity(persona);
        PersonaEntity saved = repository.save(entity);
        return toDomain(saved);
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public List<Persona> findByRol(String rol) {
        return repository.findByRol(rol).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Persona> findByBarrio(String barrio) {
        return repository.findByBarrio(barrio).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Persona> findByCiudad(String ciudad) {
        return repository.findByCiudad(ciudad).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    private Persona toDomain(PersonaEntity entity) {
        Persona persona = new Persona();
        persona.setId(entity.getId());
        persona.setNombre(entity.getNombre());
        persona.setEmail(entity.getEmail());
        persona.setRol(entity.getRol());
        persona.setCiudad(entity.getCiudad());
        persona.setBarrio(entity.getBarrio());
        persona.setGenero(entity.getGenero());
        persona.setEstrato(entity.getEstrato());
        if (entity.getFechaCreacion() != null) {
            persona.setFechaCreacion(LocalDateTime.ofInstant(entity.getFechaCreacion(), ZoneId.systemDefault()));
        }
        persona.setActivo(entity.getActivo());
        return persona;
    }

    private PersonaEntity toEntity(Persona persona) {
        PersonaEntity entity = new PersonaEntity();
        entity.setId(persona.getId());
        entity.setNombre(persona.getNombre());
        entity.setEmail(persona.getEmail());
        entity.setRol(persona.getRol());
        entity.setCiudad(persona.getCiudad());
        entity.setBarrio(persona.getBarrio());
        entity.setGenero(persona.getGenero());
        entity.setEstrato(persona.getEstrato());
        if (persona.getFechaCreacion() != null) {
            entity.setFechaCreacion(persona.getFechaCreacion().atZone(ZoneId.systemDefault()).toInstant());
        }
        entity.setActivo(persona.getActivo());
        return entity;
    }
}

package com.regression.domain.port.outbound;

import com.regression.domain.model.Persona;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PersonaRepositoryPort {
    List<Persona> findAll();
    Optional<Persona> findById(UUID id);
    Persona save(Persona persona);
    void deleteById(UUID id);
    List<Persona> findByRol(String rol);
    List<Persona> findByBarrio(String barrio);
    List<Persona> findByCiudad(String ciudad);
}

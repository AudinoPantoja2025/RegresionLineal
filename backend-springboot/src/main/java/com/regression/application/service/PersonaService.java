package com.regression.application.service;

import com.regression.domain.model.Persona;
import com.regression.domain.port.inbound.PersonaUseCase;
import com.regression.domain.port.outbound.PersonaRepositoryPort;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class PersonaService implements PersonaUseCase {

    private final PersonaRepositoryPort personaRepository;

    public PersonaService(PersonaRepositoryPort personaRepository) {
        this.personaRepository = personaRepository;
    }

    @Override
    public List<Persona> findAll() {
        return personaRepository.findAll();
    }

    @Override
    public Optional<Persona> findById(UUID id) {
        return personaRepository.findById(id);
    }

    @Override
    public Persona save(Persona persona) {
        return personaRepository.save(persona);
    }

    @Override
    public void deleteById(UUID id) {
        personaRepository.deleteById(id);
    }

    @Override
    public List<Persona> findByRol(String rol) {
        return personaRepository.findByRol(rol);
    }

    @Override
    public List<Persona> findByBarrio(String barrio) {
        return personaRepository.findByBarrio(barrio);
    }

    @Override
    public List<Persona> findByCiudad(String ciudad) {
        return personaRepository.findByCiudad(ciudad);
    }
}

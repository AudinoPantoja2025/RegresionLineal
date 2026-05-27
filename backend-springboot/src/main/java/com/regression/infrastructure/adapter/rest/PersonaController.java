package com.regression.infrastructure.adapter.rest;

import com.regression.domain.model.Persona;
import com.regression.domain.port.inbound.PersonaUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/personas")
@Tag(name = "Personas", description = "Operaciones sobre personas (Cassandra)")
public class PersonaController {

    private final PersonaUseCase personaUseCase;

    public PersonaController(PersonaUseCase personaUseCase) {
        this.personaUseCase = personaUseCase;
    }

    @GetMapping
    @Operation(summary = "Obtener todas las personas")
    public ResponseEntity<List<Persona>> findAll() {
        return ResponseEntity.ok(personaUseCase.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener persona por ID")
    public ResponseEntity<Persona> findById(@PathVariable UUID id) {
        return personaUseCase.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear una nueva persona")
    public ResponseEntity<Persona> create(@RequestBody Persona persona) {
        return ResponseEntity.status(HttpStatus.CREATED).body(personaUseCase.save(persona));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar persona por ID")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        personaUseCase.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/rol/{rol}")
    @Operation(summary = "Buscar personas por rol")
    public ResponseEntity<List<Persona>> findByRol(@PathVariable String rol) {
        return ResponseEntity.ok(personaUseCase.findByRol(rol));
    }

    @GetMapping("/barrio/{barrio}")
    @Operation(summary = "Buscar personas por barrio")
    public ResponseEntity<List<Persona>> findByBarrio(@PathVariable String barrio) {
        return ResponseEntity.ok(personaUseCase.findByBarrio(barrio));
    }
}

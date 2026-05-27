package com.regression.infrastructure.config;

import com.regression.application.service.PersonaService;
import com.regression.application.service.ProductoService;
import com.regression.domain.port.outbound.PersonaRepositoryPort;
import com.regression.domain.port.outbound.ProductoRepositoryPort;
import com.regression.infrastructure.adapter.persistence.cassandra.CassandraPersonaAdapter;
import com.regression.infrastructure.adapter.persistence.cassandra.CassandraPersonaAdapterDisabled;
import com.regression.infrastructure.adapter.persistence.cassandra.repository.SpringDataCassandraPersonaRepository;
import com.regression.infrastructure.adapter.persistence.mongodb.MongoProductoAdapter;
import com.regression.infrastructure.adapter.persistence.mongodb.repository.SpringDataMongoProductoRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class AppConfig {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    public PersonaRepositoryPort personaRepositoryPort(
            ObjectProvider<SpringDataCassandraPersonaRepository> repositoryProvider) {
        SpringDataCassandraPersonaRepository repo = repositoryProvider.getIfAvailable();
        if (repo == null) {
            return new CassandraPersonaAdapterDisabled();
        }
        return new CassandraPersonaAdapter(repo);
    }

    @Bean
    public PersonaService personaService(PersonaRepositoryPort personaRepositoryPort) {
        return new PersonaService(personaRepositoryPort);
    }

    @Bean
    public ProductoRepositoryPort productoRepositoryPort(
            SpringDataMongoProductoRepository repository) {
        return new MongoProductoAdapter(repository);
    }

    @Bean
    public ProductoService productoService(ProductoRepositoryPort productoRepositoryPort) {
        return new ProductoService(productoRepositoryPort);
    }
}

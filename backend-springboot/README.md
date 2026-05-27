# Backend Spring Boot — Servicio Principal

Arquitectura Hexagonal (Puertos y Adaptadores) con persistencia en Cassandra y MongoDB, más un cliente HTTP que se comunica con el backend Python de analítica.

## Arquitectura Hexagonal

```
┌───────────┐     ┌────────────────────┐     ┌──────────────────┐
│  REST     │────▶│  Application       │────▶│  Persistence     │
│  Controller│     │  Service (Use Case)│     │  Adapter         │
└───────────┘     └────────────────────┘     └──────────────────┘
       │                    │                          │
       │                    ▼                          ▼
       │            ┌──────────────┐          ┌──────────────┐
       │            │ Port Inbound │          │Port Outbound │
       │            │ (UseCase)    │          │ (Repository) │
       │            └──────────────┘          └──────────────┘
       │                                              │
       └──────────────────────────────────────────────┘
```

### Capas

- **Domain**: Modelos puros (`Persona`, `Producto`) + puertos (interfaces) + excepciones. Sin dependencias externas.
- **Application**: Servicios que implementan los casos de uso definidos en los puertos inbound.
- **Infrastructure**: Adaptadores concretos (Cassandra, MongoDB, REST controllers, cliente HTTP) + configuración (Swagger, beans).

## Requisitos

- Java 17
- Maven 3.8+
- Cassandra corriendo en `127.0.0.1:9042`
- MongoDB corriendo en `127.0.0.1:27017`
- Backend Python en `http://localhost:5000` (opcional para analítica)

## Ejecutar

```bash
cd backend-springboot
mvn spring-boot:run
```

La aplicación arranca en `http://localhost:8080`.

## Documentación

- **Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **OpenAPI JSON**: [http://localhost:8080/api-docs](http://localhost:8080/api-docs)

Para generar la documentación desde Postman, exporta tu colección como OpenAPI 3.0 y colócala en `src/main/resources/`, luego configura `springdoc.api-docs.path` en `application.yml`.

## Configuración

Variables de entorno (ver `.env` en la raíz del proyecto):

| Variable | Descripción | Default |
|---|---|---|
| `MONGODB_URL` | URI de conexión MongoDB | `mongodb://localhost:27017/productos` |
| `CASSANDRA_HOSTS` | Hosts de Cassandra | `127.0.0.1` |
| `CASSANDRA_PORT` | Puerto Cassandra | `9042` |
| `CASSANDRA_KEYSPACE` | Keyspace | `persona` |
| `PYTHON_SERVICE_URL` | URL del backend Python | `http://localhost:5000` |

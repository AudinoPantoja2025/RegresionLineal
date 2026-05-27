# Regresion — Sistema de Persistencia Poliglota con Analitica Predictiva

Sistema basado en microservicios que integra **tres bases de datos** (Cassandra, MongoDB, MySQL) con un backend de analítica que aplica **regresión lineal** con scikit-learn y genera gráficos con matplotlib/seaborn.

La comunicación entre servicios sigue la ruta:
```
Frontend → Spring Boot (CRUD Personas/Cassandra, CRUD Productos/MongoDB)
Frontend → Python/FastAPI (analítica, gráficos, facturas/MySQL)
Python/FastAPI → Spring Boot (lectura de Personas vía HTTP)
Python/FastAPI → Spring Boot (lectura de Productos vía HTTP)
Python/FastAPI → MySQL (lectura de facturas vía SQLAlchemy)
```

## Arquitectura

```
┌─────────────┐     ┌──────────────────┐     ┌──────────────────────┐
│  Frontend   │────▶│  Spring Boot     │────▶│  Python (FastAPI)    │
│  React+Vite │     │  (Hexagonal)     │     │  (Analisis/Graficos) │
│  :3000      │     │  :8080           │     │  :5000               │
└─────────────┘     └───────┬──────────┘     └──┬─────────┬─────────┘
                            │                    │         │
                    ┌───────┴───────┐     ┌──────┴──┐  ┌───┴──────┐
                    │  MongoDB      │     │ Cassandra│  │  MySQL   │
                    │  (Productos)  │     │ (Personas)│  │ (Ventas) │
                    └───────────────┘     └──────────┘  └──────────┘
```

### Tecnologías

| Capa | Tecnología |
|---|---|
| Frontend | React 18, Vite, React Router 6 |
| Backend Principal | Spring Boot 3.2, Java 17, Hexagonal Architecture |
| Backend Analítica | FastAPI, Python 3.12 |
| Bases de Datos | Cassandra via Docker (Personas), MongoDB (Productos), MySQL (Ventas) |
| ML/Analítica | scikit-learn, pandas, numpy, matplotlib, seaborn |
| Documentación API | Swagger/OpenAPI (Spring Boot), FastAPI Auto-docs |

## Estructura del Proyecto

```
/Regression
├── .env                          # Variables de entorno compartidas
├── docker-compose.yml            # Servicio Cassandra + init automático
├── dbs/                          # Scripts de inicialización de BD
│   ├── cassandra_init.cql
│   ├── cassandra_init.sh
│   ├── mongodb_init.js
│   └── mysql_init.sql
├── frontend/                     # React + Vite
├── backend-springboot/           # Spring Boot (Arquitectura Hexagonal)
└── backend-python/               # FastAPI (Analítica y Gráficos)
```

## Requisitos Previos

- **Java 17** + Maven
- **Python 3.12** + pip + virtualenv
- **Node.js 18+** + npm
- **Docker Desktop** (para Cassandra)
- Bases de datos corriendo: Cassandra (docker), MongoDB local, MySQL local

## Inicializar Bases de Datos

### Cassandra (via Docker)

```bash
docker-compose up -d
# Esperar ~30s a que el healthcheck e init finalicen
```

El contenedor `cassandra-init` ejecuta automáticamente `dbs/cassandra_init.cql` después del healthcheck.

### MongoDB

```bash
mongosh dbs/mongodb_init.js
```

### MySQL

```bash
mysql -u root -p < dbs/mysql_init.sql
```

## Ejecutar el Proyecto

### 1. Backend Python (puerto 5000)

```bash
cd backend-python

# Crear y activar venv (primera vez)
python -m venv ..\.venv
..\.venv\Scripts\pip install -r requirements.txt

# Iniciar servidor
..\.venv\Scripts\uvicorn app.main:app --reload --port 5000
# Docs: http://localhost:5000/docs
```

### 2. Backend Spring Boot (puerto 8080)

```bash
cd backend-springboot
mvn spring-boot:run
# Swagger: http://localhost:8080/swagger-ui.html
```

### 3. Frontend React (puerto 3000)

```bash
cd frontend
npm install
npm run dev
# App: http://localhost:3000
```

## Endpoints Principales

### Spring Boot → `http://localhost:8080/api`

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/personas` | Listar todas las personas (Cassandra) |
| GET | `/api/personas/{id}` | Persona por ID |
| GET | `/api/personas/rol/{rol}` | Filtrar por rol |
| GET | `/api/personas/barrio/{barrio}` | Filtrar por barrio |
| POST | `/api/personas` | Crear persona |
| DELETE | `/api/personas/{id}` | Eliminar persona |
| GET | `/api/productos` | Listar todos los productos (MongoDB) |
| GET | `/api/productos/{id}` | Producto por ID |
| GET | `/api/productos/categoria/{cat}` | Filtrar por categoría |
| GET | `/api/productos/precio?min=&max=` | Filtrar por rango de precio |
| POST | `/api/productos` | Crear producto |
| DELETE | `/api/productos/{id}` | Eliminar producto |
| GET | `/api/analisis/regresion-estrato-gasto` | Gráfico: Estrato vs Gasto (delega a Python) |
| GET | `/api/analisis/regresion-stock-precio` | Gráfico: Stock vs Precio (delega a Python) |
| GET | `/api/analisis/distribucion-categorias` | Gráfico: Distribución categorías (delega a Python) |
| GET | `/api/analisis/ventas-por-dia` | Gráfico: Ventas por día (delega a Python) |

### Python FastAPI → `http://localhost:5000/py-analytics`

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/py-analytics` | Lista de endpoints disponibles |
| GET | `/py-analytics/health` | Health check |
| GET | `/py-analytics/regresion-estrato-gasto` | Regresión lineal Estrato vs Gasto |
| GET | `/py-analytics/regresion-stock-precio` | Regresión lineal Stock vs Precio |
| GET | `/py-analytics/distribucion-categorias` | Stock por categoría (desde MongoDB vía Spring Boot) |
| GET | `/py-analytics/ventas-por-dia` | Tendencia de ventas diarias (desde MySQL) |
| GET | `/py-analytics/facturas` | Facturas con detalle (desde MySQL, nombres desde MongoDB) |

> Los endpoints de gráficos aceptan `?fmt=base64` para retornar base64 en lugar de PNG binario.

### Frontend → `http://localhost:3000`

| Ruta | Página | Descripción |
|---|---|---|
| `/` | Home | Dashboard principal |
| `/personas` | Personas | CRUD de personas (Cassandra vía Spring Boot) |
| `/productos` | Productos | CRUD de productos (MongoDB vía Spring Boot) |
| `/facturas` | Facturas | Lista de facturas con detalle expandible (MySQL + MongoDB) |
| `/analytics` | Analytics | 4 gráficos de análisis (Python/FastAPI) |

## Proxy de Vite

El frontend redirige automáticamente:
- `/api/*` → `http://localhost:8080/api/*` (Spring Boot)
- `/py-analytics/*` → `http://localhost:5000/py-analytics/*` (Python FastAPI)

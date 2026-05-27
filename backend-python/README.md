# Backend Python — Servicio de Analítica y Gráficos

FastAPI que extrae datos de Cassandra y MySQL, aplica modelos de **regresión lineal** con scikit-learn y genera gráficos con matplotlib + seaborn.

## Requisitos

- Python 3.12
- Cassandra corriendo en `127.0.0.1:9042` (keyspace `persona`)
- MySQL corriendo en `127.0.0.1:3306` (base de datos `ventas`)

## Instalación y Ejecución

```bash
cd backend-python
pip install -r requirements.txt
python -m app.main
```

El servidor arranca en `http://localhost:5000` con recarga automática (hot-reload).

## Documentación Interactiva

- **Swagger UI**: [http://localhost:5000/docs](http://localhost:5000/docs)
- **ReDoc**: [http://localhost:5000/redoc](http://localhost:5000/redoc)

## Endpoints

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/` | Información del servicio |
| GET | `/analytics/health` | Health check |
| GET | `/analytics/regresion-estrato-gasto` | Regresión lineal: Estrato socioeconómico vs Gasto total |
| GET | `/analytics/regresion-stock-precio` | Regresión lineal: Stock vs Precio (datos simulados) |
| GET | `/analytics/distribucion-categorias` | Distribución de productos por categoría |
| GET | `/analytics/ventas-por-dia` | Tendencia de ventas diarias con regresión lineal |

### Parámetros

Todos los endpoints de gráficos aceptan:

| Parámetro | Tipo | Default | Descripción |
|---|---|---|---|
| `fmt` | string | `png` | Formato de respuesta: `png` (binario) o `base64` |

Ejemplo con base64:
```
GET /analytics/regresion-estrato-gasto?fmt=base64
```

## Librerías

Las importaciones exactas requeridas:

```python
import pandas as pd
import numpy as np
import matplotlib.pyplot as plt
from sklearn.linear_model import LinearRegression
from sklearn.metrics import mean_squared_error, mean_absolute_error, r2_score
import seaborn as sns

sns.set(style="whitegrid")
```

## Estructura del Proyecto

```
backend-python/
├── requirements.txt
└── app/
    ├── main.py                  # FastAPI app entry point
    ├── database/
    │   ├── cassandra.py         # Conexión a Cassandra
    │   └── mysql.py             # Conexión a MySQL (SQLAlchemy)
    ├── services/
    │   └── analytics.py         # Lógica de regresión lineal y gráficos
    └── routes/
        └── analytics.py         # Rutas FastAPI
```

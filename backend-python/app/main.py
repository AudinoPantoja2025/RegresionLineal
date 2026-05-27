from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from app.routes.analytics import router as analytics_router

app = FastAPI(
    title="Regresion Analytics - Backend Python",
    description="Servicio de analisis y graficos con regresion lineal "
                "(scikit-learn) para el sistema de persistencia poliglota.",
    version="1.0.0",
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

app.include_router(analytics_router)


@app.get("/")
def root():
    return {
        "service": "Regresion Analytics Backend",
        "status": "running",
        "endpoints": [
            "/analytics/health",
            "/analytics/regresion-estrato-gasto",
            "/analytics/regresion-stock-precio",
            "/analytics/distribucion-categorias",
            "/analytics/ventas-por-dia",
            "/docs",
        ],
    }


if __name__ == "__main__":
    import uvicorn
    uvicorn.run("app.main:app", host="0.0.0.0", port=5000, reload=True)

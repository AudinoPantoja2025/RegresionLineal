import logging
from fastapi import APIRouter, Query, HTTPException
from fastapi.responses import Response
from app.services.analytics import AnalyticsService
from app.database.mysql import MySQLConnection
from app.database.producto_client import ProductoClient

logger = logging.getLogger(__name__)
router = APIRouter(prefix="/py-analytics", tags=["Analytics"])


def get_service():
    mysql = MySQLConnection()
    try:
        mysql.connect()
    except Exception as e:
        logger.warning(f"No se pudo conectar a MySQL: {e}")
    return AnalyticsService(mysql)


@router.get("")
def root():
    return {"status": "ok", "service": "backend-python analytics", "endpoints": [r.path for r in router.routes]}

@router.get("/health")
def health():
    return {"status": "ok", "service": "backend-python analytics"}


@router.get("/regresion-estrato-gasto")
def regresion_estrato_vs_gasto(
    fmt: str = Query("png", description="Formato: png o base64")
):
    svc = get_service()
    image_bytes = svc.regresion_estrato_vs_gasto(return_base64=(fmt == "base64"))
    if fmt == "base64":
        return {"image": image_bytes, "format": "base64"}
    return Response(content=image_bytes, media_type="image/png")


@router.get("/regresion-stock-precio")
def regresion_stock_vs_precio(
    fmt: str = Query("png", description="Formato: png o base64")
):
    svc = get_service()
    image_bytes = svc.regresion_stock_vs_precio(return_base64=(fmt == "base64"))
    if fmt == "base64":
        return {"image": image_bytes, "format": "base64"}
    return Response(content=image_bytes, media_type="image/png")


@router.get("/distribucion-categorias")
def distribucion_categorias(
    fmt: str = Query("png", description="Formato: png o base64")
):
    svc = get_service()
    image_bytes = svc.distribucion_categorias(return_base64=(fmt == "base64"))
    if fmt == "base64":
        return {"image": image_bytes, "format": "base64"}
    return Response(content=image_bytes, media_type="image/png")


@router.get("/ventas-por-dia")
def ventas_por_dia(
    fmt: str = Query("png", description="Formato: png o base64")
):
    svc = get_service()
    image_bytes = svc.ventas_por_dia(return_base64=(fmt == "base64"))
    if fmt == "base64":
        return {"image": image_bytes, "format": "base64"}
    return Response(content=image_bytes, media_type="image/png")


@router.get("/facturas")
def listar_facturas():
    mysql = MySQLConnection()
    try:
        mysql.connect()
        facturas = mysql.get_facturas()
        detalles = mysql.get_detalles_factura()

        if facturas.empty:
            return {"facturas": [], "detalles": []}

        if not detalles.empty:
            producto_client = ProductoClient()
            df_prod = producto_client.get_productos_dataframe()
            if not df_prod.empty:
                prod_map = dict(zip(df_prod["id"], df_prod["nombre"]))
                detalles["producto_nombre"] = detalles["producto_id"].map(prod_map).fillna(detalles["producto_id"])
            else:
                detalles["producto_nombre"] = detalles["producto_id"]

        return {
            "facturas": facturas.fillna("").to_dict(orient="records"),
            "detalles": detalles.fillna("").to_dict(orient="records") if not detalles.empty else [],
        }
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))
    finally:
        mysql.close()

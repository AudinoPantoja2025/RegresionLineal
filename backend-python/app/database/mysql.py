import os
from sqlalchemy import create_engine, text
import pandas as pd
from dotenv import load_dotenv

load_dotenv(dotenv_path=os.path.join(os.path.dirname(__file__), "..", "..", "..", ".env"))


class MySQLConnection:
    def __init__(self):
        self.engine = None

    def connect(self):
        host = os.getenv("MYSQL_HOST", "localhost")
        port = os.getenv("MYSQL_PORT", "3306")
        user = os.getenv("MYSQL_USER", "root")
        password = os.getenv("MYSQL_PASSWORD", "1234")
        database = os.getenv("MYSQL_DATABASE", "ventas")

        connection_url = (
            f"mysql+pymysql://{user}:{password}@{host}:{port}/{database}"
        )
        self.engine = create_engine(connection_url)
        return self.engine

    def close(self):
        if self.engine:
            self.engine.dispose()

    def query(self, sql: str, params: dict = None) -> pd.DataFrame:
        if self.engine is None:
            return pd.DataFrame()
        with self.engine.connect() as conn:
            result = conn.execute(text(sql), params or {})
            return pd.DataFrame(result.fetchall(), columns=result.keys())

    def get_facturas(self) -> pd.DataFrame:
        return self.query("SELECT * FROM factura")

    def get_detalles_factura(self) -> pd.DataFrame:
        return self.query("SELECT * FROM detalle_factura")

    def get_ventas_por_dia(self) -> pd.DataFrame:
        return self.query("""
            SELECT DATE(fecha) as dia, COUNT(*) as total_facturas,
                   SUM(total) as ingresos_totales
            FROM factura
            WHERE estado = 'completada'
            GROUP BY DATE(fecha)
            ORDER BY dia
        """)

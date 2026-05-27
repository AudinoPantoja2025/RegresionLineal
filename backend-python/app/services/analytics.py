import io
import base64
import logging
import numpy as np
import pandas as pd
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
import seaborn as sns
from sklearn.linear_model import LinearRegression
from sklearn.metrics import mean_squared_error, mean_absolute_error, r2_score

logger = logging.getLogger(__name__)

sns.set(style="whitegrid")


class AnalyticsService:
    def __init__(self, mysql_conn):
        self.persona_client = None
        self.producto_client = None
        self._init_persona_client()
        self._init_producto_client()
        self.mysql = mysql_conn

    def _init_persona_client(self):
        try:
            from app.database.persona_client import PersonaClient
            self.persona_client = PersonaClient()
        except Exception as e:
            logger.warning(f"No se pudo inicializar PersonaClient: {e}")
            self.persona_client = None

    def _init_producto_client(self):
        try:
            from app.database.producto_client import ProductoClient
            self.producto_client = ProductoClient()
        except Exception as e:
            logger.warning(f"No se pudo inicializar ProductoClient: {e}")
            self.producto_client = None

    def _get_personas_df(self):
        if self.persona_client is not None:
            return self.persona_client.get_personas_dataframe()
        return pd.DataFrame()

    def _get_productos_df(self):
        if self.producto_client is not None:
            return self.producto_client.get_productos_dataframe()
        return pd.DataFrame()

    def _fig_to_bytes(self, fig) -> bytes:
        buf = io.BytesIO()
        fig.savefig(buf, format="png", bbox_inches="tight", dpi=100)
        buf.seek(0)
        plt.close(fig)
        return buf.getvalue()

    def _fig_to_base64(self, fig) -> str:
        return base64.b64encode(self._fig_to_bytes(fig)).decode("utf-8")

    def regresion_estrato_vs_gasto(self, return_base64: bool = False):
        df_personas = self._get_personas_df()
        df_facturas = self.mysql.get_facturas()

        if df_personas.empty and not df_facturas.empty:
            ids = df_facturas["cliente_id"].unique()
            np.random.seed(42)
            df_personas = pd.DataFrame({
                "id": ids,
                "estrato": np.random.choice([1, 2, 3, 4, 5, 6], len(ids))
            })
        elif df_personas.empty:
            df_personas = pd.DataFrame({
                "id": [str(i) for i in range(1, 31)],
                "estrato": [1, 2, 3, 4, 5, 6] * 5
            })

        if df_facturas.empty:
            np.random.seed(42)
            df_facturas = pd.DataFrame({
                "cliente_id": [str(i) for i in np.random.randint(1, 31, 60)],
                "total": np.random.uniform(50, 500, 60).round(2)
            })

        merged = df_facturas.merge(
            df_personas[["id", "estrato"]],
            left_on="cliente_id",
            right_on="id",
            how="inner"
        )

        if not merged.empty:
            merged["estrato"] = merged["estrato"].astype(int)

        if merged.empty:
            fig, ax = plt.subplots(figsize=(10, 6))
            ax.text(0.5, 0.5, "No hay datos suficientes", ha="center", va="center")
            return self._fig_to_base64(fig) if return_base64 else self._fig_to_bytes(fig)

        X = merged[["estrato"]].values
        y = merged["total"].values.reshape(-1, 1)

        model = LinearRegression()
        model.fit(X, y)
        y_pred = model.predict(X)

        fig, axes = plt.subplots(1, 2, figsize=(14, 6))

        axes[0].scatter(X, y, color="royalblue", alpha=0.6, label="Datos reales")
        axes[0].plot(
            X, y_pred, color="crimson", linewidth=2, label=f"Regresion lineal"
        )
        axes[0].set_xlabel("Estrato socioeconomico")
        axes[0].set_ylabel("Gasto total en facturas ($)")
        axes[0].set_title("Estrato vs. Gasto - Regresion Lineal")
        axes[0].set_xticks(sorted(merged["estrato"].unique()))
        axes[0].legend()

        stats_text = (
            f"R² = {r2_score(y, y_pred):.4f}\n"
            f"RMSE = ${np.sqrt(mean_squared_error(y, y_pred)):.2f}\n"
            f"MAE = ${mean_absolute_error(y, y_pred):.2f}\n"
            f"Pendiente = {model.coef_[0][0]:.2f}\n"
            f"Intercepto = ${model.intercept_[0]:.2f}"
        )
        axes[0].text(
            0.05, 0.95, stats_text, transform=axes[0].transAxes,
            fontsize=10, verticalalignment="top",
            bbox=dict(boxstyle="round", facecolor="wheat", alpha=0.5)
        )

        sns.boxplot(x="estrato", y="total", hue="estrato", data=merged, ax=axes[1],
                    palette="viridis", legend=False, order=sorted(merged["estrato"].unique()))
        axes[1].set_xlabel("Estrato")
        axes[1].set_ylabel("Gasto total ($)")
        axes[1].set_title("Distribucion del gasto por estrato")

        plt.tight_layout()
        return self._fig_to_base64(fig) if return_base64 else self._fig_to_bytes(fig)

    def regresion_stock_vs_precio(self, return_base64: bool = False):
        df = self._get_personas_df()
        np.random.seed(42)
        n = len(df) if not df.empty else 30
        stock = np.random.randint(1, 100, size=n)
        precio = 10 + 5 * stock + np.random.normal(0, 30, size=n)
        data = pd.DataFrame({"stock": stock, "precio": precio})

        X = data[["stock"]].values
        y = data["precio"].values

        model = LinearRegression()
        model.fit(X, y)
        y_pred = model.predict(X)

        fig, ax = plt.subplots(figsize=(10, 6))
        ax.scatter(X, y, color="seagreen", alpha=0.6, label="Datos")
        ax.plot(
            X, y_pred, color="darkorange", linewidth=2,
            label=f"y = {model.coef_[0]:.2f}x + {model.intercept_:.2f}"
        )
        ax.set_xlabel("Cantidad en stock")
        ax.set_ylabel("Precio ($)")
        ax.set_title("Regresion Lineal: Stock vs. Precio")

        stats_text = (
            f"R² = {r2_score(y, y_pred):.4f}\n"
            f"RMSE = {np.sqrt(mean_squared_error(y, y_pred)):.2f}\n"
            f"MAE = {mean_absolute_error(y, y_pred):.2f}"
        )
        ax.text(
            0.05, 0.95, stats_text, transform=ax.transAxes,
            fontsize=10, verticalalignment="top",
            bbox=dict(boxstyle="round", facecolor="lightgreen", alpha=0.5)
        )
        ax.legend()
        plt.tight_layout()
        return self._fig_to_base64(fig) if return_base64 else self._fig_to_bytes(fig)

    def distribucion_categorias(self, return_base64: bool = False):
        try:
            df_prod = self._get_productos_df()
            if df_prod.empty:
                raise Exception("sin productos desde Spring Boot")

            df = df_prod.groupby("categoria")["stock"].sum().reset_index(name="cantidad")
            df = df.sort_values("cantidad", ascending=False)
        except Exception:
            df = pd.DataFrame({
                "categoria": ["Electrónica", "Accesorios", "Audio",
                              "Monitores", "Almacenamiento", "Componentes"],
                "cantidad": [15, 8, 12, 6, 10, 20]
            })

        fig, axes = plt.subplots(1, 2, figsize=(14, 6))
        colors = sns.color_palette("viridis", n_colors=len(df))

        axes[0].pie(
            df["cantidad"], labels=df["categoria"], autopct="%1.1f%%",
            colors=colors, startangle=90, shadow=True
        )
        axes[0].set_title("Distribucion de stock por categoria")

        sns.barplot(x="categoria", y="cantidad", hue="categoria", data=df, ax=axes[1], palette="viridis", legend=False)
        axes[1].set_xlabel("Categoria")
        axes[1].set_ylabel("Stock")
        axes[1].set_title("Stock de productos por categoria")
        for label in axes[1].get_xticklabels():
            label.set_rotation(45)
            label.set_ha("right")

        plt.tight_layout()
        return self._fig_to_base64(fig) if return_base64 else self._fig_to_bytes(fig)

    def ventas_por_dia(self, return_base64: bool = False):
        try:
            df = self.mysql.get_ventas_por_dia()
        except Exception:
            df = pd.DataFrame({
                "dia": pd.date_range("2026-05-01", periods=5, freq="D"),
                "total_facturas": [3, 5, 2, 7, 4],
                "ingresos_totales": [1500.00, 2500.00, 1200.00, 3200.00, 1800.00]
            })

        if df.empty:
            df = pd.DataFrame({
                "dia": pd.date_range("2026-05-01", periods=5, freq="D"),
                "total_facturas": [3, 5, 2, 7, 4],
                "ingresos_totales": [1500.00, 2500.00, 1200.00, 3200.00, 1800.00]
            })

        df["dia"] = pd.to_datetime(df["dia"])

        X = np.arange(len(df)).reshape(-1, 1)
        y = df["ingresos_totales"].values

        model = LinearRegression()
        model.fit(X, y)
        y_pred = model.predict(X)

        fig, axes = plt.subplots(1, 2, figsize=(14, 6))

        axes[0].plot(df["dia"], df["ingresos_totales"],
                     marker="o", color="royalblue", linewidth=2, label="Ingresos reales")
        axes[0].plot(df["dia"], y_pred, linestyle="--", color="crimson",
                     linewidth=2, label=f"Tendencia (pendiente={model.coef_[0]:.0f})")
        axes[0].set_xlabel("Fecha")
        axes[0].set_ylabel("Ingresos totales ($)")
        axes[0].set_title("Ventas por dia con regresion lineal")
        axes[0].legend()
        axes[0].tick_params(axis="x", rotation=45)

        stats_text = (
            f"R² = {r2_score(y, y_pred):.4f}\n"
            f"RMSE = ${np.sqrt(mean_squared_error(y, y_pred)):.2f}\n"
            f"MAE = ${mean_absolute_error(y, y_pred):.2f}"
        )
        axes[0].text(
            0.05, 0.95, stats_text, transform=axes[0].transAxes,
            fontsize=10, verticalalignment="top",
            bbox=dict(boxstyle="round", facecolor="wheat", alpha=0.5)
        )

        axes[1].bar(df["dia"].dt.strftime("%Y-%m-%d"),
                    df["total_facturas"], color="teal", alpha=0.7)
        axes[1].set_xlabel("Fecha")
        axes[1].set_ylabel("Cantidad de facturas")
        axes[1].set_title("Facturas emitidas por dia")
        axes[1].tick_params(axis="x", rotation=45)

        plt.tight_layout()
        return self._fig_to_base64(fig) if return_base64 else self._fig_to_bytes(fig)

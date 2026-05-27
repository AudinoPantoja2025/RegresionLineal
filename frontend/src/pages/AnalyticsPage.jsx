import { useState } from 'react';
import { analyticsApi } from '../api/client';
import Spinner from '../components/Spinner';

const charts = [
  { key: 'regresionEstratoGasto', label: 'Estrato vs Gasto', desc: 'Regresion lineal sobre gasto total por estrato socioeconomico (Personas + Facturas)', api: analyticsApi.regresionEstratoGasto },
  { key: 'regresionStockPrecio', label: 'Stock vs Precio', desc: 'Regresion lineal: relacion entre cantidad en stock y precio', api: analyticsApi.regresionStockPrecio },
  { key: 'distribucionCategorias', label: 'Distribucion Categorias', desc: 'Distribucion de productos por categoria (pastel + barras)', api: analyticsApi.distribucionCategorias },
  { key: 'ventasPorDia', label: 'Ventas por Dia', desc: 'Tendencia de ventas diarias con regresion lineal', api: analyticsApi.ventasPorDia },
];

export default function AnalyticsPage() {
  const [images, setImages] = useState({});
  const [loading, setLoading] = useState({});
  const [errors, setErrors] = useState({});

  const loadChart = async (chart) => {
    setLoading((prev) => ({ ...prev, [chart.key]: true }));
    setErrors((prev) => ({ ...prev, [chart.key]: null }));
    try {
      const url = await chart.api();
      setImages((prev) => ({ ...prev, [chart.key]: url }));
    } catch {
      setErrors((prev) => ({ ...prev, [chart.key]: 'Error al cargar grafico' }));
    } finally {
      setLoading((prev) => ({ ...prev, [chart.key]: false }));
    }
  };

  return (
    <div className="page">
      <div className="page-header">
        <h1>Analytics</h1>
        <span className="badge-db">Python / scikit-learn</span>
      </div>
      <p className="page-desc">
        Graficos generados con matplotlib + seaborn utilizando regresion lineal
        de scikit-learn sobre datos de Cassandra y MySQL.
      </p>

      <div className="charts-grid">
        {charts.map((c) => (
          <div key={c.key} className="chart-card">
            <div className="chart-card-header">
              <h3>{c.label}</h3>
              <p>{c.desc}</p>
            </div>
            <div className="chart-card-body">
              {loading[c.key] && <Spinner text="Generando grafico..." />}
              {errors[c.key] && <div className="alert alert-danger">{errors[c.key]}</div>}
              {images[c.key] && !loading[c.key] && (
                <img src={images[c.key]} alt={c.label} className="chart-img" />
              )}
              {!images[c.key] && !loading[c.key] && !errors[c.key] && (
                <div className="chart-placeholder">
                  <p>Presiona el boton para generar el grafico!!</p>
                </div>
              )}
            </div>
            <div className="chart-card-footer">
              <button
                className="btn btn-primary"
                onClick={() => loadChart(c)}
                disabled={loading[c.key]}
              >
                {loading[c.key] ? 'Generando...' : 'Generar Grafico'}
              </button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}

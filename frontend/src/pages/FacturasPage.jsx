import { useState, useEffect } from 'react';
import { facturasApi } from '../api/client';
import Spinner from '../components/Spinner';

export default function FacturasPage() {
  const [data, setData] = useState({ facturas: [], detalles: [] });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [expanded, setExpanded] = useState(null);

  useEffect(() => {
    (async () => {
      setLoading(true);
      try {
        const res = await facturasApi.getAll();
        setData(res);
      } catch {
        setError('Error al cargar facturas');
      } finally {
        setLoading(false);
      }
    })();
  }, []);

  const getDetalles = (facturaId) =>
    data.detalles.filter((d) => d.factura_id === facturaId);

  return (
    <div className="page">
      <div className="page-header">
        <h1>Facturas / Ventas</h1>
        <span className="badge-db">MySQL</span>
      </div>

      {loading && <Spinner text="Cargando facturas..." />}
      {error && <div className="alert alert-danger">{error}</div>}

      {!loading && !error && (
        <div className="table-wrapper">
          <table className="table">
            <thead>
              <tr>
                <th>Número</th>
                <th>Fecha</th>
                <th>Total</th>
                <th>Estado</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {data.facturas.length === 0 && (
                <tr><td colSpan={5} className="empty">Sin facturas</td></tr>
              )}
              {data.facturas.map((f) => (
                <tr key={f.id}>
                  <td><code>{f.numero}</code></td>
                  <td>{f.fecha}</td>
                  <td>${parseFloat(f.total).toFixed(2)}</td>
                  <td><span className={`tag tag-${f.estado}`}>{f.estado}</span></td>
                  <td>
                    <button
                      className="btn btn-secondary btn-sm"
                      onClick={() => setExpanded(expanded === f.id ? null : f.id)}
                    >
                      {expanded === f.id ? 'Ocultar' : 'Detalle'}
                    </button>
                  </td>
                </tr>
              ))}
              {expanded && (
                <tr>
                  <td colSpan={5} style={{ padding: 0 }}>
                    <div className="detail-table-wrapper">
                      <table className="table table-detail">
                        <thead>
                          <tr>
                            <th>Producto</th>
                            <th>Cantidad</th>
                            <th>Precio Unit.</th>
                            <th>Subtotal</th>
                          </tr>
                        </thead>
                        <tbody>
                          {getDetalles(expanded).length === 0 && (
                            <tr><td colSpan={4} className="empty">Sin detalle</td></tr>
                          )}
                          {getDetalles(expanded).map((d) => (
                            <tr key={d.id}>
                              <td>{d.producto_nombre}</td>
                              <td>{d.cantidad}</td>
                              <td>${parseFloat(d.precio_unitario).toFixed(2)}</td>
                              <td>${parseFloat(d.subtotal).toFixed(2)}</td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}

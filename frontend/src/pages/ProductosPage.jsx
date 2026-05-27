import { useState, useEffect, useCallback } from 'react';
import { productosApi } from '../api/client';
import Spinner from '../components/Spinner';

export default function ProductosPage() {
  const [productos, setProductos] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [filterCat, setFilterCat] = useState('');
  const [minP, setMinP] = useState('');
  const [maxP, setMaxP] = useState('');

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      let data;
      if (filterCat) {
        data = await productosApi.findByCategoria(filterCat);
      } else if (minP && maxP) {
        data = await productosApi.findByPrecio(Number(minP), Number(maxP));
      } else {
        data = await productosApi.getAll();
      }
      setProductos(data);
    } catch {
      setError('Error al cargar productos');
    } finally {
      setLoading(false);
    }
  }, [filterCat, minP, maxP]);

  useEffect(() => {
    load();
  }, [load]);

  const handleDelete = async (id) => {
    if (!confirm('Eliminar este producto?')) return;
    try {
      await productosApi.deleteById(id);
      setProductos((prev) => prev.filter((p) => p.id !== id));
    } catch {
      alert('Error al eliminar');
    }
  };

  return (
    <div className="page">
      <div className="page-header">
        <h1>Productos</h1>
        <span className="badge-db">MongoDB</span>
      </div>

      <div className="filters">
        <input
          placeholder="Filtrar por categoria"
          value={filterCat}
          onChange={(e) => { setFilterCat(e.target.value); setMinP(''); setMaxP(''); }}
        />
        <input
          type="number"
          placeholder="Precio min"
          value={minP}
          onChange={(e) => { setMinP(e.target.value); setFilterCat(''); }}
        />
        <input
          type="number"
          placeholder="Precio max"
          value={maxP}
          onChange={(e) => { setMaxP(e.target.value); setFilterCat(''); }}
        />
        <button className="btn btn-secondary" onClick={() => { setFilterCat(''); setMinP(''); setMaxP(''); }}>
          Limpiar
        </button>
      </div>

      {loading && <Spinner text="Cargando productos..." />}
      {error && <div className="alert alert-danger">{error}</div>}

      {!loading && !error && (
        <div className="table-wrapper">
          <table className="table">
            <thead>
              <tr>
                <th>Codigo</th>
                <th>Nombre</th>
                <th>Precio</th>
                <th>Stock</th>
                <th>Categoria</th>
                <th>Activo</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {productos.length === 0 && (
                <tr><td colSpan={7} className="empty">Sin resultados</td></tr>
              )}
              {productos.map((p) => (
                <tr key={p.id}>
                  <td><code>{p.codigo}</code></td>
                  <td>{p.nombre}</td>
                  <td>${p.precio?.toFixed(2)}</td>
                  <td>{p.stock}</td>
                  <td><span className="tag">{p.categoria}</span></td>
                  <td>{p.activo ? '✅' : '❌'}</td>
                  <td>
                    <button className="btn btn-danger btn-sm" onClick={() => handleDelete(p.id)}>
                      Eliminar
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}

import { useState, useEffect, useCallback } from 'react';
import { personasApi } from '../api/client';
import Spinner from '../components/Spinner';

export default function PersonasPage() {
  const [personas, setPersonas] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [filterRol, setFilterRol] = useState('');
  const [filterBarrio, setFilterBarrio] = useState('');

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      let data;
      if (filterRol) {
        data = await personasApi.findByRol(filterRol);
      } else if (filterBarrio) {
        data = await personasApi.findByBarrio(filterBarrio);
      } else {
        data = await personasApi.getAll();
      }
      setPersonas(data);
    } catch (e) {
      setError('Error al cargar personas');
    } finally {
      setLoading(false);
    }
  }, [filterRol, filterBarrio]);

  useEffect(() => {
    load();
  }, [load]);

  const handleDelete = async (id) => {
    if (!confirm('Eliminar esta persona?')) return;
    try {
      await personasApi.deleteById(id);
      setPersonas((prev) => prev.filter((p) => p.id !== id));
    } catch {
      alert('Error al eliminar');
    }
  };

  return (
    <div className="page">
      <div className="page-header">
        <h1>Personas</h1>
        <span className="badge-db">Cassandra</span>
      </div>

      <div className="filters">
        <input
          placeholder="Filtrar por rol (cliente / empleado)"
          value={filterRol}
          onChange={(e) => { setFilterRol(e.target.value); setFilterBarrio(''); }}
        />
        <input
          placeholder="Filtrar por barrio"
          value={filterBarrio}
          onChange={(e) => { setFilterBarrio(e.target.value); setFilterRol(''); }}
        />
        <button className="btn btn-secondary" onClick={() => { setFilterRol(''); setFilterBarrio(''); }}>
          Limpiar
        </button>
      </div>

      {loading && <Spinner text="Cargando personas..." />}
      {error && <div className="alert alert-danger">{error}</div>}

      {!loading && !error && (
        <div className="table-wrapper">
          <table className="table">
            <thead>
              <tr>
                <th>Nombre</th>
                <th>Email</th>
                <th>Rol</th>
                <th>Ciudad</th>
                <th>Barrio</th>
                <th>Estrato</th>
                <th>Genero</th>
                <th>Activo</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {personas.length === 0 && (
                <tr><td colSpan={9} className="empty">Sin resultados</td></tr>
              )}
              {personas.map((p) => (
                <tr key={p.id}>
                  <td>{p.nombre}</td>
                  <td>{p.email}</td>
                  <td><span className={`tag tag-${p.rol}`}>{p.rol}</span></td>
                  <td>{p.ciudad}</td>
                  <td>{p.barrio}</td>
                  <td>{p.estrato}</td>
                  <td>{p.genero}</td>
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

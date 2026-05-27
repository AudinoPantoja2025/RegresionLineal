import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { analyticsApi } from '../api/client';
import Spinner from '../components/Spinner';

const cards = [
  {
    title: 'Personas',
    desc: 'Gestion de personas desde Cassandra. Visualiza, filtra por rol o barrio.',
    path: '/personas',
    color: '#2563eb',
    icon: '👤',
  },
  {
    title: 'Productos',
    desc: 'Catalogo de productos desde MongoDB. Filtra por categoria y precio.',
    path: '/productos',
    color: '#059669',
    icon: '📦',
  },
  {
    title: 'Analytics',
    desc: 'Graficos con regresion lineal generados por scikit-learn + Seaborn.',
    path: '/analytics',
    color: '#d97706',
    icon: '📈',
  },
];

export default function Home() {
  const navigate = useNavigate();
  const [health, setHealth] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    analyticsApi
      .health()
      .then(setHealth)
      .catch(() => setError('Python backend no disponible'));
  }, []);

  return (
    <div className="page">
      <section className="hero">
        <h1>Regresion</h1>
        <p className="hero-subtitle">
          Sistema de persistencia poliglota con analítica predictiva
        </p>
        <div className="hero-badges">
          <span className="badge">Cassandra</span>
          <span className="badge">MongoDB</span>
          <span className="badge">MySQL</span>
          <span className="badge">scikit-learn</span>
        </div>
      </section>

      <section className="cards-grid">
        {cards.map((c) => (
          <button
            key={c.title}
            className="card"
            style={{ '--card-color': c.color }}
            onClick={() => navigate(c.path)}
          >
            <span className="card-icon">{c.icon}</span>
            <h3>{c.title}</h3>
            <p>{c.desc}</p>
            <span className="card-cta">Ir a {c.title} &rarr;</span>
          </button>
        ))}
      </section>

      {error && (
        <div className="alert alert-warning">{error}</div>
      )}
      {health && (
        <div className="alert alert-success">
          Python Analytics: {health.status} &mdash; {health.service}
        </div>
      )}
    </div>
  );
}

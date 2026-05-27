import { Routes, Route, Navigate } from 'react-router-dom';
import Layout from './components/Layout';
import Home from './pages/Home';
import PersonasPage from './pages/PersonasPage';
import ProductosPage from './pages/ProductosPage';
import FacturasPage from './pages/FacturasPage';
import AnalyticsPage from './pages/AnalyticsPage';

export default function App() {
  return (
    <Layout>
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/personas" element={<PersonasPage />} />
        <Route path="/productos" element={<ProductosPage />} />
        <Route path="/facturas" element={<FacturasPage />} />
        <Route path="/analytics" element={<AnalyticsPage />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </Layout>
  );
}

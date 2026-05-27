const SPRINGBOOT_BASE = '/api';
const PYTHON_BASE = '/py-analytics';

async function request(base, path, options = {}) {
  const res = await fetch(`${base}${path}`, {
    headers: { 'Content-Type': 'application/json', ...options.headers },
    ...options,
  });
  if (!res.ok) {
    const error = new Error(`HTTP ${res.status}: ${res.statusText}`);
    error.status = res.status;
    throw error;
  }
  const ct = res.headers.get('content-type') || '';
  if (ct.includes('image/png')) {
    const blob = await res.blob();
    return URL.createObjectURL(blob);
  }
  return res.json();
}

export const personasApi = {
  getAll: () => request(SPRINGBOOT_BASE, '/personas'),
  getById: (id) => request(SPRINGBOOT_BASE, `/personas/${id}`),
  create: (data) =>
    request(SPRINGBOOT_BASE, '/personas', {
      method: 'POST',
      body: JSON.stringify(data),
    }),
  deleteById: (id) =>
    request(SPRINGBOOT_BASE, `/personas/${id}`, { method: 'DELETE' }),
  findByRol: (rol) => request(SPRINGBOOT_BASE, `/personas/rol/${rol}`),
  findByBarrio: (barrio) => request(SPRINGBOOT_BASE, `/personas/barrio/${barrio}`),
};

export const productosApi = {
  getAll: () => request(SPRINGBOOT_BASE, '/productos'),
  getById: (id) => request(SPRINGBOOT_BASE, `/productos/${id}`),
  create: (data) =>
    request(SPRINGBOOT_BASE, '/productos', {
      method: 'POST',
      body: JSON.stringify(data),
    }),
  deleteById: (id) =>
    request(SPRINGBOOT_BASE, `/productos/${id}`, { method: 'DELETE' }),
  findByCategoria: (cat) => request(SPRINGBOOT_BASE, `/productos/categoria/${cat}`),
  findByPrecio: (min, max) =>
    request(SPRINGBOOT_BASE, `/productos/precio?min=${min}&max=${max}`),
};

export const facturasApi = {
  getAll: () => request(PYTHON_BASE, '/facturas'),
};

export const analyticsApi = {
  regresionEstratoGasto: () =>
    request(PYTHON_BASE, '/regresion-estrato-gasto'),
  regresionStockPrecio: () =>
    request(PYTHON_BASE, '/regresion-stock-precio'),
  distribucionCategorias: () =>
    request(PYTHON_BASE, '/distribucion-categorias'),
  ventasPorDia: () => request(PYTHON_BASE, '/ventas-por-dia'),
  health: () => request(PYTHON_BASE, '/health'),
};

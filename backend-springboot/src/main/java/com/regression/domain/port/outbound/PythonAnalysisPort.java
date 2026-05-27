package com.regression.domain.port.outbound;

public interface PythonAnalysisPort {
    byte[] getRegresionEstratoVsGasto();
    byte[] getRegresionStockVsPrecio();
    byte[] getDistribucionCategorias();
    byte[] getVentasPorDia();
}

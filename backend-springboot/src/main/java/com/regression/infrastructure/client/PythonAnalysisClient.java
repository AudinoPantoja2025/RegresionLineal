package com.regression.infrastructure.client;

import com.regression.domain.port.outbound.PythonAnalysisPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class PythonAnalysisClient implements PythonAnalysisPort {

    private final RestTemplate restTemplate;
    private final String pythonBaseUrl;

    public PythonAnalysisClient(RestTemplate restTemplate,
                                @Value("${python.service.base-url}") String pythonBaseUrl) {
        this.restTemplate = restTemplate;
        this.pythonBaseUrl = pythonBaseUrl;
    }

    @Override
    public byte[] getRegresionEstratoVsGasto() {
        return fetchImage("/py-analytics/regresion-estrato-gasto");
    }

    @Override
    public byte[] getRegresionStockVsPrecio() {
        return fetchImage("/py-analytics/regresion-stock-precio");
    }

    @Override
    public byte[] getDistribucionCategorias() {
        return fetchImage("/py-analytics/distribucion-categorias");
    }

    @Override
    public byte[] getVentasPorDia() {
        return fetchImage("/py-analytics/ventas-por-dia");
    }

    private byte[] fetchImage(String path) {
        ResponseEntity<byte[]> response = restTemplate.getForEntity(
                pythonBaseUrl + path, byte[].class);
        return response.getBody();
    }
}

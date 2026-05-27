package com.regression.infrastructure.adapter.rest;

import com.regression.domain.port.outbound.PythonAnalysisPort;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analisis")
@Tag(name = "Analisis", description = "Endpoint de analisis que delegan al backend Python")
public class AnalisisController {

    private final PythonAnalysisPort pythonAnalysis;

    public AnalisisController(PythonAnalysisPort pythonAnalysis) {
        this.pythonAnalysis = pythonAnalysis;
    }

    @GetMapping(value = "/regresion-estrato-gasto", produces = MediaType.IMAGE_PNG_VALUE)
    @Operation(summary = "Regresion lineal: Estrato vs Gasto")
    public ResponseEntity<byte[]> regresionEstratoVsGasto() {
        return ResponseEntity.ok(pythonAnalysis.getRegresionEstratoVsGasto());
    }

    @GetMapping(value = "/regresion-stock-precio", produces = MediaType.IMAGE_PNG_VALUE)
    @Operation(summary = "Regresion lineal: Stock vs Precio")
    public ResponseEntity<byte[]> regresionStockVsPrecio() {
        return ResponseEntity.ok(pythonAnalysis.getRegresionStockVsPrecio());
    }

    @GetMapping(value = "/distribucion-categorias", produces = MediaType.IMAGE_PNG_VALUE)
    @Operation(summary = "Distribucion de productos por categoria")
    public ResponseEntity<byte[]> distribucionCategorias() {
        return ResponseEntity.ok(pythonAnalysis.getDistribucionCategorias());
    }

    @GetMapping(value = "/ventas-por-dia", produces = MediaType.IMAGE_PNG_VALUE)
    @Operation(summary = "Ventas agregadas por dia")
    public ResponseEntity<byte[]> ventasPorDia() {
        return ResponseEntity.ok(pythonAnalysis.getVentasPorDia());
    }
}

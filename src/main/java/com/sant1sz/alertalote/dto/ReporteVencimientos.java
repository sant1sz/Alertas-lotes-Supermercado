package com.sant1sz.alertalote.dto;

import java.time.LocalDate;
import java.util.List;

/** Resumen de un negocio: lotes vencidos y próximos a vencer, del más urgente al menos urgente. */
public record ReporteVencimientos(
        Long idNegocio,
        String nombreTienda,
        LocalDate fechaReporte,
        int diasAnticipacion,
        List<LoteResponse> vencidos,
        List<LoteResponse> proximosAVencer,
        int unidadesVencidas,
        int unidadesProximasAVencer
) { }

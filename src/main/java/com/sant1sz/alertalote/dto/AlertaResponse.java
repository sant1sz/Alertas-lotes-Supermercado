package com.sant1sz.alertalote.dto;

import com.sant1sz.alertalote.model.Alerta;
import com.sant1sz.alertalote.model.TipoAlerta;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Datos de una alerta que devuelve la API. */
public record AlertaResponse(
        Long idAlerta,
        Long idLote,
        String nombreProducto,
        TipoAlerta tipo,
        LocalDate fechaVencimiento,
        Long diasRestantes,
        String mensaje,
        LocalDateTime fechaGeneracion,
        boolean atendida
) {
    public static AlertaResponse desde(Alerta alerta) {
        var lote = alerta.getLote();
        return new AlertaResponse(
                alerta.getIdAlerta(),
                lote != null ? lote.getIdLote() : null,
                lote != null && lote.getProducto() != null ? lote.getProducto().getNombre() : null,
                alerta.getTipo(),
                alerta.getFechaVencimiento(),
                alerta.getDiasRestantes(),
                alerta.getMensaje(),
                alerta.getFechaGeneracion(),
                alerta.isAtendida());
    }
}

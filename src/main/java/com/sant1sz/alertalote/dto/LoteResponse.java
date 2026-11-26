package com.sant1sz.alertalote.dto;

import com.sant1sz.alertalote.model.Lote;
import com.sant1sz.alertalote.model.Producto;

import java.time.LocalDate;

/** Datos de un lote que devuelve la API. */
public record LoteResponse(
        Long idLote,
        String codigoBarras,
        String nombreProducto,
        Long idNegocio,
        Integer cantidad,
        LocalDate fechaVencimiento,
        String ubicacion
) {
    public static LoteResponse desde(Lote lote) {
        Producto producto = lote.getProducto();
        return new LoteResponse(
                lote.getIdLote(),
                producto != null ? producto.getCodigoBarras() : null,
                producto != null ? producto.getNombre() : null,
                producto != null && producto.getNegocio() != null ? producto.getNegocio().getIdNegocio() : null,
                lote.getCantidad(),
                lote.getFechaVencimiento(),
                lote.getUbicacion());
    }
}

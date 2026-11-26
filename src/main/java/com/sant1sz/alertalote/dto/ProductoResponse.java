package com.sant1sz.alertalote.dto;

import com.sant1sz.alertalote.model.Negocio;
import com.sant1sz.alertalote.model.Producto;

/** Datos de un producto que devuelve la API (sin exponer la entidad del negocio completa). */
public record ProductoResponse(
        String codigoBarras,
        String nombre,
        String categoria,
        Long idNegocio,
        String nombreTienda
) {
    public static ProductoResponse desde(Producto producto) {
        Negocio negocio = producto.getNegocio();
        return new ProductoResponse(
                producto.getCodigoBarras(),
                producto.getNombre(),
                producto.getCategoria(),
                negocio != null ? negocio.getIdNegocio() : null,
                negocio != null ? negocio.getNombreTienda() : null);
    }
}

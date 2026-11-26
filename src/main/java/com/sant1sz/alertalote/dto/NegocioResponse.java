package com.sant1sz.alertalote.dto;

import com.sant1sz.alertalote.model.Negocio;

/** Datos de un negocio que devuelve la API. */
public record NegocioResponse(
        Long idNegocio,
        String nombreTienda,
        String telefonoWhatsapp
) {
    public static NegocioResponse desde(Negocio negocio) {
        return new NegocioResponse(negocio.getIdNegocio(), negocio.getNombreTienda(), negocio.getTelefonoWhatsapp());
    }
}

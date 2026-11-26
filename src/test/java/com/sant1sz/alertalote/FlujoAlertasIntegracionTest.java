package com.sant1sz.alertalote;

import com.sant1sz.alertalote.dto.LoteRequest;
import com.sant1sz.alertalote.dto.MensajeWhatsapp;
import com.sant1sz.alertalote.dto.NegocioRequest;
import com.sant1sz.alertalote.dto.ProductoRequest;
import com.sant1sz.alertalote.dto.ReporteVencimientos;
import com.sant1sz.alertalote.model.Alerta;
import com.sant1sz.alertalote.model.Negocio;
import com.sant1sz.alertalote.model.TipoAlerta;
import com.sant1sz.alertalote.service.AlertaService;
import com.sant1sz.alertalote.service.LoteService;
import com.sant1sz.alertalote.service.NegocioService;
import com.sant1sz.alertalote.service.ProductoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Prueba de punta a punta contra la base H2: registra un negocio, productos y lotes,
 * genera las alertas y arma el mensaje de WhatsApp.
 */
@SpringBootTest
@Transactional
class FlujoAlertasIntegracionTest {

    @Autowired private NegocioService negocioService;
    @Autowired private ProductoService productoService;
    @Autowired private LoteService loteService;
    @Autowired private AlertaService alertaService;
    /** El mismo reloj de la aplicación (hora de Colombia), para que "hoy" coincida aunque el servidor esté en UTC. */
    @Autowired private Clock reloj;

    @Test
    void generaAlertasYMensajeDeWhatsapp() {
        LocalDate hoy = LocalDate.now(reloj);
        Negocio tienda = negocioService.crear(new NegocioRequest("Minimercado La Esquina", "300 123 4567"));
        Negocio otra = negocioService.crear(new NegocioRequest("Tienda Don Pepe", "301 765 4321"));

        productoService.crear(new ProductoRequest("7700000000001", "Leche entera 1 L", "Lácteos", tienda.getIdNegocio()));
        productoService.crear(new ProductoRequest("7700000000002", "Pan tajado", "Panadería", tienda.getIdNegocio()));
        productoService.crear(new ProductoRequest("7700000000003", "Arroz 500 g", "Granos", tienda.getIdNegocio()));
        productoService.crear(new ProductoRequest("7700000000004", "Yogur", "Lácteos", otra.getIdNegocio()));

        loteService.crear(new LoteRequest("7700000000001", 10, hoy.minusDays(2), "Nevera 1"));   // vencido
        loteService.crear(new LoteRequest("7700000000002", 5, hoy.plusDays(3), null));           // próximo
        loteService.crear(new LoteRequest("7700000000003", 20, hoy.plusDays(90), "Estante 4")); // sin riesgo
        loteService.crear(new LoteRequest("7700000000004", 8, hoy.plusDays(1), null));           // de otro negocio

        // El reporte solo trae los lotes del negocio pedido, ya separados
        ReporteVencimientos reporte = loteService.reporte(tienda.getIdNegocio(), 7);
        assertEquals(1, reporte.vencidos().size());
        assertEquals(1, reporte.proximosAVencer().size());
        assertEquals("Leche entera 1 L", reporte.vencidos().get(0).nombreProducto());

        // Genera una alerta por lote en riesgo y no las repite en una segunda revisión
        List<Alerta> nuevas = alertaService.generarAlertas();
        assertEquals(3, nuevas.size());
        assertTrue(alertaService.generarAlertas().isEmpty());

        List<Alerta> pendientes = alertaService.pendientes(tienda.getIdNegocio());
        assertEquals(2, pendientes.size());
        assertEquals(TipoAlerta.VENCIDO, pendientes.get(0).getTipo());

        MensajeWhatsapp mensaje = alertaService.mensajeWhatsapp(tienda.getIdNegocio());
        assertEquals("573001234567", mensaje.telefono());
        assertEquals(2, mensaje.alertasIncluidas());
        assertTrue(mensaje.enlace().startsWith("https://wa.me/573001234567?text="));
        assertTrue(mensaje.mensaje().contains("Leche entera 1 L"));
    }

    @Test
    void filtrarPorNegocioNoMezclaTiendas() {
        LocalDate hoy = LocalDate.now(reloj);
        Negocio a = negocioService.crear(new NegocioRequest("Tienda A", "3001112233"));
        Negocio b = negocioService.crear(new NegocioRequest("Tienda B", "3004445566"));
        productoService.crear(new ProductoRequest("A-1", "Queso", "Lácteos", a.getIdNegocio()));
        productoService.crear(new ProductoRequest("B-1", "Jamón", "Carnes", b.getIdNegocio()));
        loteService.crear(new LoteRequest("A-1", 3, hoy.minusDays(1), null));
        loteService.crear(new LoteRequest("B-1", 4, hoy.minusDays(1), null));

        assertEquals(1, loteService.vencidos(a.getIdNegocio()).size());
        assertEquals(1, loteService.vencidos(b.getIdNegocio()).size());
        assertEquals(2, loteService.vencidos(null).size());
    }
}

package com.sant1sz.alertalote.controller;

import com.sant1sz.alertalote.dto.AlertaResponse;
import com.sant1sz.alertalote.dto.MensajeWhatsapp;
import com.sant1sz.alertalote.service.AlertaService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alertas")
public class AlertaController {

    private final AlertaService alertaService;

    public AlertaController(AlertaService alertaService) {
        this.alertaService = alertaService;
    }

    /** Alertas sin atender, de la más urgente a la menos urgente. Filtra por negocio con ?negocio=1 */
    @GetMapping
    public List<AlertaResponse> pendientes(@RequestParam(name = "negocio", required = false) Long idNegocio) {
        return alertaService.pendientes(idNegocio).stream().map(AlertaResponse::desde).toList();
    }

    /** Ejecuta la revisión ahora mismo (además de la automática diaria) y devuelve las alertas nuevas. */
    @PostMapping("/generar")
    public List<AlertaResponse> generar() {
        return alertaService.generarAlertas().stream().map(AlertaResponse::desde).toList();
    }

    @PatchMapping("/{id}/atendida")
    public AlertaResponse marcarAtendida(@PathVariable Long id) {
        return AlertaResponse.desde(alertaService.marcarAtendida(id));
    }

    /** Mensaje con las alertas pendientes del negocio y enlace wa.me para enviarlo por WhatsApp. */
    @GetMapping("/whatsapp/{idNegocio}")
    public MensajeWhatsapp whatsapp(@PathVariable Long idNegocio) {
        return alertaService.mensajeWhatsapp(idNegocio);
    }
}

package com.sant1sz.alertalote.controller;

import com.sant1sz.alertalote.dto.NegocioRequest;
import com.sant1sz.alertalote.dto.NegocioResponse;
import com.sant1sz.alertalote.dto.ReporteVencimientos;
import com.sant1sz.alertalote.service.LoteService;
import com.sant1sz.alertalote.service.NegocioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/negocios")
public class NegocioController {

    private final NegocioService negocioService;
    private final LoteService loteService;

    public NegocioController(NegocioService negocioService, LoteService loteService) {
        this.negocioService = negocioService;
        this.loteService = loteService;
    }

    @GetMapping
    public List<NegocioResponse> listar() {
        return negocioService.listar().stream().map(NegocioResponse::desde).toList();
    }

    @GetMapping("/{id}")
    public NegocioResponse obtener(@PathVariable Long id) {
        return NegocioResponse.desde(negocioService.obtener(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NegocioResponse crear(@Valid @RequestBody NegocioRequest datos) {
        return NegocioResponse.desde(negocioService.crear(datos));
    }

    @PutMapping("/{id}")
    public NegocioResponse actualizar(@PathVariable Long id, @Valid @RequestBody NegocioRequest datos) {
        return NegocioResponse.desde(negocioService.actualizar(id, datos));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        negocioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    /** Lotes vencidos y próximos a vencer del negocio, del más urgente al menos urgente. */
    @GetMapping("/{id}/reporte")
    public ReporteVencimientos reporte(@PathVariable Long id,
                                       @RequestParam(defaultValue = "7") int dias) {
        return loteService.reporte(id, dias);
    }
}

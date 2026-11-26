package com.sant1sz.alertalote.controller;

import com.sant1sz.alertalote.dto.LoteRequest;
import com.sant1sz.alertalote.dto.LoteResponse;
import com.sant1sz.alertalote.dto.MovimientoRequest;
import com.sant1sz.alertalote.model.Lote;
import com.sant1sz.alertalote.service.LoteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lotes")
public class LoteController {

    private final LoteService loteService;

    public LoteController(LoteService loteService) {
        this.loteService = loteService;
    }

    /** Todos los lotes, o solo los de un negocio con ?negocio=1 */
    @GetMapping
    public List<LoteResponse> listar(@RequestParam(name = "negocio", required = false) Long idNegocio) {
        return aRespuesta(loteService.listar(idNegocio));
    }

    @GetMapping("/{id}")
    public LoteResponse obtener(@PathVariable Long id) {
        return LoteResponse.desde(loteService.obtener(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LoteResponse crear(@Valid @RequestBody LoteRequest datos) {
        return LoteResponse.desde(loteService.crear(datos));
    }

    @PutMapping("/{id}")
    public LoteResponse actualizar(@PathVariable Long id, @Valid @RequestBody LoteRequest datos) {
        return LoteResponse.desde(loteService.actualizar(id, datos));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        loteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    /** Descuenta unidades del lote (venta, merma o retiro). */
    @PostMapping("/{id}/retiros")
    public LoteResponse retirar(@PathVariable Long id, @Valid @RequestBody MovimientoRequest movimiento) {
        return LoteResponse.desde(loteService.retirarUnidades(id, movimiento.cantidad()));
    }

    /** Lotes con unidades que vencen entre hoy y dentro de ?dias=N días. */
    @GetMapping("/proximos-a-vencer")
    public List<LoteResponse> proximosAVencer(@RequestParam(defaultValue = "7") int dias,
                                              @RequestParam(name = "negocio", required = false) Long idNegocio) {
        return aRespuesta(loteService.proximosAVencer(dias, idNegocio));
    }

    /** Lotes con unidades cuya fecha de vencimiento ya pasó. */
    @GetMapping("/vencidos")
    public List<LoteResponse> vencidos(@RequestParam(name = "negocio", required = false) Long idNegocio) {
        return aRespuesta(loteService.vencidos(idNegocio));
    }

    private static List<LoteResponse> aRespuesta(List<Lote> lotes) {
        return lotes.stream().map(LoteResponse::desde).toList();
    }
}

package com.sant1sz.alertalote.controller;

import com.sant1sz.alertalote.dto.ProductoActualizarRequest;
import com.sant1sz.alertalote.dto.LoteResponse;
import com.sant1sz.alertalote.dto.ProductoRequest;
import com.sant1sz.alertalote.dto.ProductoResponse;
import com.sant1sz.alertalote.service.LoteService;
import com.sant1sz.alertalote.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService productoService;
    private final LoteService loteService;

    public ProductoController(ProductoService productoService, LoteService loteService) {
        this.productoService = productoService;
        this.loteService = loteService;
    }

    /** Todos los productos, o solo los de un negocio con ?negocio=1 */
    @GetMapping
    public List<ProductoResponse> listar(@RequestParam(name = "negocio", required = false) Long idNegocio) {
        return productoService.listar(idNegocio).stream().map(ProductoResponse::desde).toList();
    }

    @GetMapping("/{codigoBarras}")
    public ProductoResponse obtener(@PathVariable String codigoBarras) {
        return ProductoResponse.desde(productoService.obtener(codigoBarras));
    }

    @GetMapping("/{codigoBarras}/lotes")
    public List<LoteResponse> lotesDelProducto(@PathVariable String codigoBarras) {
        return loteService.listarPorProducto(codigoBarras).stream().map(LoteResponse::desde).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoResponse crear(@Valid @RequestBody ProductoRequest datos) {
        return ProductoResponse.desde(productoService.crear(datos));
    }

    @PutMapping("/{codigoBarras}")
    public ProductoResponse actualizar(@PathVariable String codigoBarras,
                                       @Valid @RequestBody ProductoActualizarRequest datos) {
        return ProductoResponse.desde(productoService.actualizar(codigoBarras, datos));
    }

    @DeleteMapping("/{codigoBarras}")
    public ResponseEntity<Void> eliminar(@PathVariable String codigoBarras) {
        productoService.eliminar(codigoBarras);
        return ResponseEntity.noContent().build();
    }
}

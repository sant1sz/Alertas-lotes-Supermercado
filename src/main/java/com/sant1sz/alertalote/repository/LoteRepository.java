package com.sant1sz.alertalote.repository;

import com.sant1sz.alertalote.model.Lote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LoteRepository extends JpaRepository<Lote, Long> {

    /*
     * En las tres consultas, idNegocio es opcional: si llega null se devuelven los lotes de todos los negocios.
     * El filtro se hace en la base de datos (no en memoria) y con LEFT JOIN para no perder lotes sin producto.
     */

    /** Lotes con unidades que vencen entre hoy y la fecha límite (incluidas), ordenados por fecha. */
    @Query("""
            SELECT l FROM Lote l
            LEFT JOIN l.producto p
            LEFT JOIN p.negocio n
            WHERE l.cantidad > 0
              AND l.fechaVencimiento BETWEEN :hoy AND :fechaLimite
              AND (:idNegocio IS NULL OR n.idNegocio = :idNegocio)
            ORDER BY l.fechaVencimiento ASC
            """)
    List<Lote> findProximosAVencer(@Param("hoy") LocalDate hoy,
                                   @Param("fechaLimite") LocalDate fechaLimite,
                                   @Param("idNegocio") Long idNegocio);

    /** Lotes con unidades cuya fecha de vencimiento ya pasó. */
    @Query("""
            SELECT l FROM Lote l
            LEFT JOIN l.producto p
            LEFT JOIN p.negocio n
            WHERE l.cantidad > 0
              AND l.fechaVencimiento < :hoy
              AND (:idNegocio IS NULL OR n.idNegocio = :idNegocio)
            ORDER BY l.fechaVencimiento ASC
            """)
    List<Lote> findVencidos(@Param("hoy") LocalDate hoy, @Param("idNegocio") Long idNegocio);

    /** Todos los lotes con unidades que vencen hasta la fecha límite (vencidos y próximos). */
    @Query("""
            SELECT l FROM Lote l
            LEFT JOIN l.producto p
            LEFT JOIN p.negocio n
            WHERE l.cantidad > 0
              AND l.fechaVencimiento <= :fechaLimite
              AND (:idNegocio IS NULL OR n.idNegocio = :idNegocio)
            """)
    List<Lote> findEnRiesgo(@Param("fechaLimite") LocalDate fechaLimite, @Param("idNegocio") Long idNegocio);

    List<Lote> findByProductoNegocioIdNegocio(Long idNegocio);

    List<Lote> findByProductoCodigoBarras(String codigoBarras);

    boolean existsByProductoCodigoBarras(String codigoBarras);
}

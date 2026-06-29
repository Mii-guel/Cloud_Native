package com.transporte.guias.repository;

import com.transporte.guias.entity.GuiaDespacho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface GuiaDespachoRepository extends JpaRepository<GuiaDespacho, Long> {
    List<GuiaDespacho> findByTransportista(String transportista);
    List<GuiaDespacho> findByFechaDespacho(LocalDate fecha);
    List<GuiaDespacho> findByTransportistaAndFechaDespacho(String transportista, LocalDate fecha);
}

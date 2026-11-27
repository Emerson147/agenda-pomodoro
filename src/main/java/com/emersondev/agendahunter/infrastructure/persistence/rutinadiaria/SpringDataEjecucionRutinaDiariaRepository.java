package com.emersondev.agendahunter.infrastructure.persistence.rutinadiaria;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataEjecucionRutinaDiariaRepository extends JpaRepository<EjecucionRutinaDiariaJpaEntity, UUID> {
    Optional<EjecucionRutinaDiariaJpaEntity> findByRutinaIdAndFecha(UUID rutinaId, LocalDate fecha);
    List<EjecucionRutinaDiariaJpaEntity> findByPracticanteIdAndFecha(UUID practicanteId, LocalDate fecha);
}

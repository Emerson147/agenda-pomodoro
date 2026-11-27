package com.emersondev.agendahunter.domain.repository;

import com.emersondev.agendahunter.domain.model.CalendarioSiembra;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CalendarioSiembraRepository {
    void guardar(CalendarioSiembra planificacion);
    Optional<CalendarioSiembra> buscarPorPracticanteIdYFecha(UUID practicanteId, LocalDate fecha);
    List<CalendarioSiembra> buscarPorPracticanteYRango(UUID practicanteId, LocalDate desde, LocalDate hasta);
    List<CalendarioSiembra> buscarAbiertosHastaFecha(LocalDate fechaLimite);
}

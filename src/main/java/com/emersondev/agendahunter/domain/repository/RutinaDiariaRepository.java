package com.emersondev.agendahunter.domain.repository;

import com.emersondev.agendahunter.domain.model.EjecucionRutinaDiaria;
import com.emersondev.agendahunter.domain.model.RutinaDiaria;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RutinaDiariaRepository {
    void guardar(RutinaDiaria rutina);
    Optional<RutinaDiaria> buscarPorId(UUID id);
    List<RutinaDiaria> listarPorPracticante(UUID practicanteId);
    void eliminar(UUID id);
    Optional<EjecucionRutinaDiaria> buscarEjecucionDiaria(UUID rutinaId, LocalDate fecha);
    void guardarEjecucionDiaria(EjecucionRutinaDiaria ejecucion);
    List<EjecucionRutinaDiaria> buscarEjecucionesPorPracticanteYFecha(UUID practicanteId, LocalDate fecha);
}

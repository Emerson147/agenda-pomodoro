package com.emersondev.agendahunter.application.usecase.planificacion;

import com.emersondev.agendahunter.domain.exception.DomainException;
import com.emersondev.agendahunter.domain.model.CalendarioSiembra;
import com.emersondev.agendahunter.domain.model.EjecucionRutinaDiaria;
import com.emersondev.agendahunter.domain.model.RutinaDiaria;
import com.emersondev.agendahunter.domain.repository.CalendarioSiembraRepository;
import com.emersondev.agendahunter.domain.repository.RutinaDiariaRepository;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@RequiredArgsConstructor
public class PlanificarRutinaDiariaUseCase {
    private final RutinaDiariaRepository rutinaRepository;
    private final CalendarioSiembraRepository calendarioSiembraRepository;

    public void ejecutar(UUID practicanteId, UUID rutinaId, LocalDate fecha, String faseDia, String horaProgramada) {
        RutinaDiaria rutina = rutinaRepository.buscarPorId(rutinaId)
                .orElseThrow(() -> DomainException.notFound("Rutina diaria no encontrada."));

        if (!rutina.getPracticanteId().equals(practicanteId)) {
            throw DomainException.forbidden("No tienes permiso para planificar esta rutina.");
        }

        CalendarioSiembra planificacion = calendarioSiembraRepository
                .buscarPorPracticanteIdYFecha(practicanteId, fecha)
                .orElseGet(() -> new CalendarioSiembra(practicanteId, fecha));

        planificacion.agregarRutinaDiaria(rutina);

        EjecucionRutinaDiaria ejecucion = rutinaRepository.buscarEjecucionDiaria(rutinaId, fecha)
                .map(existente -> {
                    existente.programar(faseDia, horaProgramada);
                    return existente;
                })
                .orElseGet(() -> EjecucionRutinaDiaria.iniciar(rutinaId, practicanteId, fecha, faseDia, horaProgramada));

        rutinaRepository.guardarEjecucionDiaria(ejecucion);
        calendarioSiembraRepository.guardar(planificacion);
    }
}

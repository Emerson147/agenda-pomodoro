package com.emersondev.agendahunter.application.usecase.planificacion;

import com.emersondev.agendahunter.domain.exception.DomainException;
import com.emersondev.agendahunter.domain.model.CalendarioSiembra;
import com.emersondev.agendahunter.domain.repository.CalendarioSiembraRepository;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class ObtenerHistorialAgendaUseCase {

    private static final long MAX_RANGO_DIAS = 90;

    private final CalendarioSiembraRepository calendarioSiembraRepository;

    public List<CalendarioSiembra> ejecutar(UUID practicanteId, LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null) {
            throw new DomainException("Las fechas 'desde' y 'hasta' son obligatorias.");
        }
        if (desde.isAfter(hasta)) {
            throw new DomainException("La fecha 'desde' no puede ser posterior a 'hasta'.");
        }
        if (ChronoUnit.DAYS.between(desde, hasta) > MAX_RANGO_DIAS) {
            throw new DomainException("El rango máximo de consulta es de " + MAX_RANGO_DIAS + " días.");
        }
        return calendarioSiembraRepository.buscarPorPracticanteYRango(practicanteId, desde, hasta);
    }
}

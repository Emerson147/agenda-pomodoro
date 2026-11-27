package com.emersondev.agendahunter.application.usecase.planificacion;

import com.emersondev.agendahunter.domain.model.CalendarioSiembra;
import com.emersondev.agendahunter.domain.repository.CalendarioSiembraRepository;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class ObtenerAgendaDiaUseCase {

    private final CalendarioSiembraRepository calendarioSiembraRepository;

    public Optional<CalendarioSiembra> ejecutar(UUID practicanteId, LocalDate fecha) {
        return calendarioSiembraRepository.buscarPorPracticanteIdYFecha(practicanteId, fecha);
    }
}

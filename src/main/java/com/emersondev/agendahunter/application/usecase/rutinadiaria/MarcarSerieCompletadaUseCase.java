package com.emersondev.agendahunter.application.usecase.rutinadiaria;

import com.emersondev.agendahunter.domain.exception.DomainException;
import com.emersondev.agendahunter.domain.model.EjecucionRutinaDiaria;
import com.emersondev.agendahunter.domain.model.Practicante;
import com.emersondev.agendahunter.domain.model.RutinaDiaria;
import com.emersondev.agendahunter.domain.repository.CalendarioSiembraRepository;
import com.emersondev.agendahunter.domain.repository.PracticanteRepository;
import com.emersondev.agendahunter.domain.repository.RutinaDiariaRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

public class MarcarSerieCompletadaUseCase {
    private final RutinaDiariaRepository repository;
    private final CalendarioSiembraRepository calendarioRepository;
    private final PracticanteRepository practicanteRepository;
    private final Clock clock;

    public MarcarSerieCompletadaUseCase(
            RutinaDiariaRepository repository,
            CalendarioSiembraRepository calendarioRepository,
            PracticanteRepository practicanteRepository,
            Clock clock
    ) {
        this.repository = repository;
        this.calendarioRepository = calendarioRepository;
        this.practicanteRepository = practicanteRepository;
        this.clock = clock;
    }

    public void ejecutar(UUID practicanteId, UUID id) {
        ejecutar(practicanteId, id, null);
    }

    public void ejecutar(UUID practicanteId, UUID id, LocalDate fecha) {
        RutinaDiaria rutina = repository.buscarPorId(id)
                .orElseThrow(() -> DomainException.notFound("Rutina diaria no encontrada."));
        if (!rutina.getPracticanteId().equals(practicanteId)) {
            throw DomainException.forbidden("No tienes permiso para modificar esta rutina.");
        }

        LocalDate fechaObjetivo = fecha != null ? fecha : resolverFechaLocal(practicanteId);
        calendarioRepository.buscarPorPracticanteIdYFecha(practicanteId, fechaObjetivo)
                .ifPresent(cal -> {
                    if (cal.isDiaCerrado()) {
                        throw DomainException.conflict("No puedes marcar series en un día que ya está cerrado.");
                    }
                });

        EjecucionRutinaDiaria ejecucion = repository.buscarEjecucionDiaria(id, fechaObjetivo)
                .orElseGet(() -> EjecucionRutinaDiaria.iniciar(
                        id, practicanteId, fechaObjetivo, rutina.getFaseDia(), rutina.getHoraProgramada()
                ));

        ejecucion.marcarSerieCompletada(rutina.getSeriesTotales());
        repository.guardarEjecucionDiaria(ejecucion);
    }

    private LocalDate resolverFechaLocal(UUID practicanteId) {
        ZoneId zona = practicanteRepository.buscarPorId(practicanteId)
                .map(Practicante::resolverZonaHoraria)
                .orElse(ZoneId.of(Practicante.ZONA_HORARIA_DEFAULT));
        return LocalDate.now(clock.withZone(zona));
    }
}

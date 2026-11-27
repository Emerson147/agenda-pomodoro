package com.emersondev.agendahunter.application.usecase.tareaenfoque;

import com.emersondev.agendahunter.domain.exception.DomainException;
import com.emersondev.agendahunter.domain.model.TareaEnfoque;
import com.emersondev.agendahunter.domain.repository.TareaEnfoqueRepository;

import java.time.Clock;
import java.util.UUID;

public class CompletarCicloActualUseCase {
    private final TareaEnfoqueRepository repository;
    private final Clock clock;

    public CompletarCicloActualUseCase(TareaEnfoqueRepository repository) {
        this(repository, Clock.systemDefaultZone());
    }

    public CompletarCicloActualUseCase(TareaEnfoqueRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public void ejecutar(UUID practicanteId, UUID id) {
        TareaEnfoque tarea = repository.buscarPorId(id)
                .orElseThrow(() -> DomainException.notFound("Tarea de enfoque no encontrada."));
        if (!tarea.getPracticanteId().equals(practicanteId)) {
            throw DomainException.forbidden("No tienes permiso para completar el ciclo de esta tarea.");
        }
        tarea.completarCicloActual(clock);
        repository.guardar(tarea);
    }
}

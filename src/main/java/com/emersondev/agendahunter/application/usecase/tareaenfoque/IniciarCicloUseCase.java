package com.emersondev.agendahunter.application.usecase.tareaenfoque;

import com.emersondev.agendahunter.domain.exception.DomainException;
import com.emersondev.agendahunter.domain.model.TareaEnfoque;
import com.emersondev.agendahunter.domain.model.TipoCiclo;
import com.emersondev.agendahunter.domain.repository.TareaEnfoqueRepository;

import java.time.Clock;
import java.util.UUID;

public class IniciarCicloUseCase {
    private final TareaEnfoqueRepository repository;
    private final Clock clock;

    public IniciarCicloUseCase(TareaEnfoqueRepository repository) {
        this(repository, Clock.systemDefaultZone());
    }

    public IniciarCicloUseCase(TareaEnfoqueRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public void ejecutar(UUID practicanteId, UUID id, int duracionMinutos, TipoCiclo tipo) {
        TareaEnfoque tarea = repository.buscarPorId(id)
                .orElseThrow(() -> DomainException.notFound("Tarea de enfoque no encontrada."));
        if (!tarea.getPracticanteId().equals(practicanteId)) {
            throw DomainException.forbidden("No tienes permiso para iniciar un ciclo en esta tarea.");
        }
        if (repository.existeCicloEnCursoParaPracticante(practicanteId)) {
            throw DomainException.conflict("Ya tienes un ciclo Pomodoro en curso. Complétalo o interrúmpelo antes de iniciar otro.");
        }
        tarea.iniciarCiclo(duracionMinutos, tipo, clock);
        repository.guardar(tarea);
    }
}

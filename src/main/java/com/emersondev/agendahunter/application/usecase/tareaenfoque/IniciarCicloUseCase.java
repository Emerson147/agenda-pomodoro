package com.emersondev.agendahunter.application.usecase.tareaenfoque;

import com.emersondev.agendahunter.domain.exception.DomainException;
import com.emersondev.agendahunter.domain.model.TareaEnfoque;
import com.emersondev.agendahunter.domain.model.TipoCiclo;
import com.emersondev.agendahunter.domain.repository.TareaEnfoqueRepository;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class IniciarCicloUseCase {
    private final TareaEnfoqueRepository repository;

    public void ejecutar(UUID practicanteId, UUID id, int duracionMinutos, TipoCiclo tipo) {
        TareaEnfoque tarea = repository.buscarPorId(id)
                .orElseThrow(() -> DomainException.notFound("Tarea de enfoque no encontrada."));
        if (!tarea.getPracticanteId().equals(practicanteId)) {
            throw DomainException.forbidden("No tienes permiso para iniciar un ciclo en esta tarea.");
        }
        tarea.iniciarCiclo(duracionMinutos, tipo);
        repository.guardar(tarea);
    }
}

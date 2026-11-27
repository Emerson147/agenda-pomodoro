package com.emersondev.agendahunter.application.usecase.tareaenfoque;

import com.emersondev.agendahunter.domain.exception.DomainException;
import com.emersondev.agendahunter.domain.model.TareaEnfoque;
import com.emersondev.agendahunter.domain.repository.TareaEnfoqueRepository;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class CompletarCicloActualUseCase {
    private final TareaEnfoqueRepository repository;

    public void ejecutar(UUID practicanteId, UUID id) {
        TareaEnfoque tarea = repository.buscarPorId(id)
                .orElseThrow(() -> DomainException.notFound("Tarea de enfoque no encontrada."));
        if (!tarea.getPracticanteId().equals(practicanteId)) {
            throw DomainException.forbidden("No tienes permiso para completar el ciclo de esta tarea.");
        }
        tarea.completarCicloActual();
        repository.guardar(tarea);
    }
}

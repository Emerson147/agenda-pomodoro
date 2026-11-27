package com.emersondev.agendahunter.application.usecase.tareaenfoque;

import com.emersondev.agendahunter.domain.exception.DomainException;
import com.emersondev.agendahunter.domain.model.TareaEnfoque;
import com.emersondev.agendahunter.domain.repository.TareaEnfoqueRepository;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class CompletarTareaEnfoqueUseCase {
    private final TareaEnfoqueRepository repository;

    public void ejecutar(UUID practicanteId, UUID id) {
        TareaEnfoque tarea = repository.buscarPorId(id)
                .orElseThrow(() -> DomainException.notFound("Tarea de enfoque no encontrada."));
        if (!tarea.getPracticanteId().equals(practicanteId)) {
            throw DomainException.forbidden("No tienes permiso para completar esta tarea de enfoque.");
        }
        tarea.completar();
        repository.guardar(tarea);
    }
}

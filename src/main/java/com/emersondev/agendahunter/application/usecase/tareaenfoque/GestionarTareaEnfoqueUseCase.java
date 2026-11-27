package com.emersondev.agendahunter.application.usecase.tareaenfoque;

import com.emersondev.agendahunter.domain.exception.DomainException;
import com.emersondev.agendahunter.domain.model.CicloEnfoque;
import com.emersondev.agendahunter.domain.model.TareaEnfoque;
import com.emersondev.agendahunter.domain.repository.TareaEnfoqueRepository;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class GestionarTareaEnfoqueUseCase {

    public record CicloActivo(UUID tareaId, String tituloTarea, CicloEnfoque ciclo, long segundosRestantes) {}

    private final TareaEnfoqueRepository repository;
    private final Clock clock;

    public GestionarTareaEnfoqueUseCase(TareaEnfoqueRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public List<TareaEnfoque> listar(UUID practicanteId) {
        return repository.listarPorPracticante(practicanteId);
    }

    public Optional<CicloActivo> obtenerCicloActivo(UUID practicanteId) {
        return repository.buscarConCicloEnCurso(practicanteId)
                .flatMap(tarea -> tarea.obtenerCicloActivo().map(ciclo -> {
                    LocalDateTime finEstimado = ciclo.getHoraInicio().plusMinutes(ciclo.getDuracionMinutos());
                    long restantes = Math.max(0, Duration.between(LocalDateTime.now(clock), finEstimado).getSeconds());
                    return new CicloActivo(tarea.getId(), tarea.getTitulo(), ciclo, restantes);
                }));
    }

    public TareaEnfoque actualizar(UUID practicanteId, UUID id, String nuevoTitulo, int nuevosPomodorosEstimados) {
        TareaEnfoque tarea = obtenerPropia(practicanteId, id);
        tarea.actualizar(nuevoTitulo, nuevosPomodorosEstimados);
        repository.guardar(tarea);
        return tarea;
    }

    public void eliminar(UUID practicanteId, UUID id) {
        TareaEnfoque tarea = obtenerPropia(practicanteId, id);
        if (tarea.tieneCicloEnCurso()) {
            throw DomainException.conflict("Interrumpe o completa el ciclo en curso antes de eliminar esta tarea.");
        }
        repository.eliminar(id);
    }

    private TareaEnfoque obtenerPropia(UUID practicanteId, UUID id) {
        TareaEnfoque tarea = repository.buscarPorId(id)
                .orElseThrow(() -> DomainException.notFound("Tarea de enfoque no encontrada."));
        if (!tarea.getPracticanteId().equals(practicanteId)) {
            throw DomainException.forbidden("No tienes permiso para acceder a esta tarea de enfoque.");
        }
        return tarea;
    }
}

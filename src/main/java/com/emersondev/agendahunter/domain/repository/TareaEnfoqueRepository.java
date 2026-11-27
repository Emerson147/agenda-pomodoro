package com.emersondev.agendahunter.domain.repository;

import com.emersondev.agendahunter.domain.model.TareaEnfoque;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TareaEnfoqueRepository {
    void guardar(TareaEnfoque tareaEnfoque);
    Optional<TareaEnfoque> buscarPorId(UUID id);
    List<TareaEnfoque> listarPorPracticante(UUID practicanteId);
    Optional<TareaEnfoque> buscarConCicloEnCurso(UUID practicanteId);
    boolean existeCicloEnCursoParaPracticante(UUID practicanteId);
    void eliminar(UUID id);
}

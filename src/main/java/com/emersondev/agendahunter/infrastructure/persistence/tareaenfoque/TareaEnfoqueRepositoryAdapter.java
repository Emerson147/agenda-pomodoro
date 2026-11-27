package com.emersondev.agendahunter.infrastructure.persistence.tareaenfoque;

import com.emersondev.agendahunter.domain.model.CicloEnfoque;
import com.emersondev.agendahunter.domain.model.EstadoCiclo;
import com.emersondev.agendahunter.domain.model.TareaEnfoque;
import com.emersondev.agendahunter.domain.repository.TareaEnfoqueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class TareaEnfoqueRepositoryAdapter implements TareaEnfoqueRepository {
    private final SpringDataTareaEnfoqueRepository jpaRepository;

    @Override
    @Transactional
    public void guardar(TareaEnfoque tarea) {
        TareaEnfoqueJpaEntity entity = new TareaEnfoqueJpaEntity(
                tarea.getId(),
                tarea.getPracticanteId(),
                tarea.getTitulo(),
                tarea.isCompletado(),
                tarea.getPomodorosEstimados(),
                tarea.getCiclos().stream().map(c -> new CicloEnfoqueJpaEntity(
                        c.getId(), c.getHoraInicio(), c.getHoraFin(), c.getEstado(), c.getDuracionMinutos(), c.getTipo()
                )).collect(Collectors.toList()),
                tarea.getFaseDia(),
                tarea.getHoraProgramada()
        );
        jpaRepository.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TareaEnfoque> buscarPorId(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TareaEnfoque> listarPorPracticante(UUID practicanteId) {
        return jpaRepository.findByPracticanteId(practicanteId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TareaEnfoque> buscarConCicloEnCurso(UUID practicanteId) {
        return jpaRepository.findTareasConCicloEnEstado(practicanteId, EstadoCiclo.EN_CURSO).stream()
                .findFirst()
                .map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existeCicloEnCursoParaPracticante(UUID practicanteId) {
        return jpaRepository.existsCicloConEstadoParaPracticante(practicanteId, EstadoCiclo.EN_CURSO);
    }

    @Override
    @Transactional
    public void eliminar(UUID id) {
        jpaRepository.deleteById(id);
    }

    private TareaEnfoque toDomain(TareaEnfoqueJpaEntity entity) {
        var ciclos = entity.getCiclos() != null
                ? entity.getCiclos().stream()
                .map(c -> new CicloEnfoque(
                        c.getId(), c.getHoraInicio(), c.getHoraFin(), c.getEstado(), c.getDuracionMinutos(), c.getTipo()
                ))
                .collect(Collectors.toList())
                : List.<CicloEnfoque>of();
        return new TareaEnfoque(
                entity.getId(),
                entity.getPracticanteId(),
                entity.getTitulo(),
                entity.isCompletado(),
                entity.getPomodorosEstimados(),
                ciclos,
                entity.getFaseDia(),
                entity.getHoraProgramada()
        );
    }
}

package com.emersondev.agendahunter.infrastructure.persistence.tareaenfoque;

import com.emersondev.agendahunter.domain.model.EstadoCiclo;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataTareaEnfoqueRepository extends JpaRepository<TareaEnfoqueJpaEntity, UUID> {

    @Override
    @EntityGraph(attributePaths = "ciclos")
    Optional<TareaEnfoqueJpaEntity> findById(UUID id);

    @EntityGraph(attributePaths = "ciclos")
    List<TareaEnfoqueJpaEntity> findByPracticanteId(UUID practicanteId);

    @EntityGraph(attributePaths = "ciclos")
    @Query("SELECT DISTINCT t FROM TareaEnfoqueJpaEntity t JOIN t.ciclos c WHERE t.practicanteId = :practicanteId AND c.estado = :estado")
    List<TareaEnfoqueJpaEntity> findTareasConCicloEnEstado(
            @Param("practicanteId") UUID practicanteId,
            @Param("estado") EstadoCiclo estado
    );

    @Query("SELECT COUNT(c) > 0 FROM TareaEnfoqueJpaEntity t JOIN t.ciclos c WHERE t.practicanteId = :practicanteId AND c.estado = :estado")
    boolean existsCicloConEstadoParaPracticante(
            @Param("practicanteId") UUID practicanteId,
            @Param("estado") EstadoCiclo estado
    );
}

package com.emersondev.agendahunter.infrastructure.persistence.rutinadiaria;

import com.emersondev.agendahunter.domain.model.EjecucionRutinaDiaria;
import com.emersondev.agendahunter.domain.model.RutinaDiaria;
import com.emersondev.agendahunter.domain.repository.RutinaDiariaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class RutinaDiariaRepositoryAdapter implements RutinaDiariaRepository {
    private final SpringDataRutinaDiariaRepository jpaRepository;
    private final SpringDataEjecucionRutinaDiariaRepository ejecucionJpaRepository;

    @Override
    public void guardar(RutinaDiaria rutina) {
        RutinaDiariaJpaEntity entity = new RutinaDiariaJpaEntity(
                rutina.getId(),
                rutina.getPracticanteId(),
                rutina.getTitulo(),
                rutina.getSeriesTotales(),
                rutina.getSeriesCompletadas(),
                rutina.getFaseDia(),
                rutina.getHoraProgramada()
        );
        jpaRepository.save(entity);
    }

    @Override
    public Optional<RutinaDiaria> buscarPorId(UUID id) {
        return jpaRepository.findById(id).map(this::toRutinaDomain);
    }

    @Override
    public List<RutinaDiaria> listarPorPracticante(UUID practicanteId) {
        return jpaRepository.findByPracticanteId(practicanteId).stream()
                .map(this::toRutinaDomain)
                .toList();
    }

    @Override
    public void eliminar(UUID id) {
        jpaRepository.deleteById(id);
    }

    private RutinaDiaria toRutinaDomain(RutinaDiariaJpaEntity entity) {
        return new RutinaDiaria(
                entity.getId(),
                entity.getPracticanteId(),
                entity.getTitulo(),
                entity.getSeriesTotales(),
                entity.getSeriesCompletadas(),
                entity.getFaseDia(),
                entity.getHoraProgramada()
        );
    }

    @Override
    public Optional<EjecucionRutinaDiaria> buscarEjecucionDiaria(UUID rutinaId, LocalDate fecha) {
        return ejecucionJpaRepository.findByRutinaIdAndFecha(rutinaId, fecha).map(this::toDomain);
    }

    @Override
    public void guardarEjecucionDiaria(EjecucionRutinaDiaria ejecucion) {
        EjecucionRutinaDiariaJpaEntity entity = new EjecucionRutinaDiariaJpaEntity(
                ejecucion.getId(),
                ejecucion.getRutinaId(),
                ejecucion.getPracticanteId(),
                ejecucion.getFecha(),
                ejecucion.getSeriesCompletadas(),
                ejecucion.getFaseDia(),
                ejecucion.getHoraProgramada()
        );
        ejecucionJpaRepository.save(entity);
    }

    @Override
    public List<EjecucionRutinaDiaria> buscarEjecucionesPorPracticanteYFecha(UUID practicanteId, LocalDate fecha) {
        return ejecucionJpaRepository.findByPracticanteIdAndFecha(practicanteId, fecha).stream()
                .map(this::toDomain)
                .toList();
    }

    private EjecucionRutinaDiaria toDomain(EjecucionRutinaDiariaJpaEntity entity) {
        return new EjecucionRutinaDiaria(
                entity.getId(),
                entity.getRutinaId(),
                entity.getPracticanteId(),
                entity.getFecha(),
                entity.getSeriesCompletadas(),
                entity.getFaseDia(),
                entity.getHoraProgramada()
        );
    }
}

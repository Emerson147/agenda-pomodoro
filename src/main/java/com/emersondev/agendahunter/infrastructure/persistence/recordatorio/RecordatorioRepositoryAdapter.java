package com.emersondev.agendahunter.infrastructure.persistence.recordatorio;

import com.emersondev.agendahunter.domain.model.Recordatorio;
import com.emersondev.agendahunter.domain.repository.RecordatorioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class RecordatorioRepositoryAdapter implements RecordatorioRepository {
    private final SpringDataRecordatorioRepository jpaRepository;

    @Override
    public void guardar(Recordatorio recordatorio) {
        RecordatorioJpaEntity entity = new RecordatorioJpaEntity(
                recordatorio.getId(),
                recordatorio.getPracticanteId(),
                recordatorio.getTitulo(),
                recordatorio.isCompletado(),
                recordatorio.getFaseDia(),
                recordatorio.getHoraProgramada()
        );
        jpaRepository.save(entity);
    }

    @Override
    public Optional<Recordatorio> buscarPorId(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Recordatorio> listarPorPracticante(UUID practicanteId) {
        return jpaRepository.findByPracticanteId(practicanteId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void eliminar(UUID id) {
        jpaRepository.deleteById(id);
    }

    private Recordatorio toDomain(RecordatorioJpaEntity entity) {
        return new Recordatorio(
                entity.getId(),
                entity.getPracticanteId(),
                entity.getTitulo(),
                entity.isCompletado(),
                entity.getFaseDia(),
                entity.getHoraProgramada()
        );
    }
}

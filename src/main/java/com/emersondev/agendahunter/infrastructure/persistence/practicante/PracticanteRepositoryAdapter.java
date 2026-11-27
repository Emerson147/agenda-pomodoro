package com.emersondev.agendahunter.infrastructure.persistence.practicante;

import com.emersondev.agendahunter.domain.model.Practicante;
import com.emersondev.agendahunter.domain.repository.PracticanteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class PracticanteRepositoryAdapter implements PracticanteRepository {

    private final SpringDataPracticanteRepository jpaRepository;

    @Override
    public void guardar(Practicante practicante) {
        PracticanteJpaEntity entity = new PracticanteJpaEntity(
                practicante.getId(),
                practicante.getNombre(),
                practicante.getEmail(),
                practicante.getPassword(),
                practicante.getZonaHoraria()
        );
        jpaRepository.save(entity);
    }

    @Override
    public Optional<Practicante> buscarPorId(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Practicante> buscarPorEmail(String email) {
        return jpaRepository.findByEmail(email).map(this::toDomain);
    }

    @Override
    public List<Practicante> buscarPorIds(Collection<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return jpaRepository.findAllById(ids).stream()
                .map(this::toDomain)
                .toList();
    }

    private Practicante toDomain(PracticanteJpaEntity entity) {
        return new Practicante(
                entity.getId(),
                entity.getNombre(),
                entity.getEmail(),
                entity.getPassword(),
                entity.getZonaHoraria()
        );
    }
}

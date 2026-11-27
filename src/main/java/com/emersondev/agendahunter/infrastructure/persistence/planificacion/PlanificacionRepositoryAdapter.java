package com.emersondev.agendahunter.infrastructure.persistence.planificacion;

import com.emersondev.agendahunter.domain.model.CalendarioSiembra;
import com.emersondev.agendahunter.domain.model.CicloEnfoque;
import com.emersondev.agendahunter.domain.model.Recordatorio;
import com.emersondev.agendahunter.domain.model.Reflexion;
import com.emersondev.agendahunter.domain.model.RutinaDiaria;
import com.emersondev.agendahunter.domain.model.TareaEnfoque;
import com.emersondev.agendahunter.domain.repository.CalendarioSiembraRepository;
import com.emersondev.agendahunter.infrastructure.persistence.recordatorio.RecordatorioJpaEntity;
import com.emersondev.agendahunter.infrastructure.persistence.recordatorio.SpringDataRecordatorioRepository;
import com.emersondev.agendahunter.infrastructure.persistence.rutinadiaria.EjecucionRutinaDiariaJpaEntity;
import com.emersondev.agendahunter.infrastructure.persistence.rutinadiaria.RutinaDiariaJpaEntity;
import com.emersondev.agendahunter.infrastructure.persistence.rutinadiaria.SpringDataEjecucionRutinaDiariaRepository;
import com.emersondev.agendahunter.infrastructure.persistence.rutinadiaria.SpringDataRutinaDiariaRepository;
import com.emersondev.agendahunter.infrastructure.persistence.tareaenfoque.SpringDataTareaEnfoqueRepository;
import com.emersondev.agendahunter.infrastructure.persistence.tareaenfoque.TareaEnfoqueJpaEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class PlanificacionRepositoryAdapter implements CalendarioSiembraRepository {

    private final SpringDataPlanificacionRepository jpaRepository;
    private final SpringDataRecordatorioRepository recordatorioJpaRepository;
    private final SpringDataTareaEnfoqueRepository tareaJpaRepository;
    private final SpringDataRutinaDiariaRepository rutinaJpaRepository;
    private final SpringDataEjecucionRutinaDiariaRepository ejecucionRutinaRepository;

    @Override
    @Transactional
    public void guardar(CalendarioSiembra planificacion) {
        CalendarioSiembraJpaEntity entity = jpaRepository.findById(planificacion.getId())
                .orElseGet(CalendarioSiembraJpaEntity::new);

        entity.setId(planificacion.getId());
        entity.setPracticanteId(planificacion.getPracticanteId());
        entity.setFecha(planificacion.getFecha());
        entity.setDiaCerrado(planificacion.isDiaCerrado());

        List<RecordatorioJpaEntity> recordatoriosRefs = planificacion.getRecordatorios().stream()
                .map(r -> recordatorioJpaRepository.getReferenceById(r.getId()))
                .collect(Collectors.toCollection(ArrayList::new));
        entity.setRecordatorios(recordatoriosRefs);

        List<TareaEnfoqueJpaEntity> enfoquesRefs = planificacion.getTareasEnfoque().stream()
                .map(t -> tareaJpaRepository.getReferenceById(t.getId()))
                .collect(Collectors.toCollection(ArrayList::new));
        entity.setTareasEnfoque(enfoquesRefs);

        List<RutinaDiariaJpaEntity> rutinasRefs = planificacion.getRutinasDiarias().stream()
                .map(r -> rutinaJpaRepository.getReferenceById(r.getId()))
                .collect(Collectors.toCollection(ArrayList::new));
        entity.setRutinasDiarias(rutinasRefs);

        sincronizarReflexiones(entity, planificacion.getReflexiones());

        jpaRepository.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CalendarioSiembra> buscarPorPracticanteIdYFecha(UUID practicanteId, LocalDate fecha) {
        return jpaRepository.findByPracticanteIdAndFecha(practicanteId, fecha)
                .map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CalendarioSiembra> buscarPorPracticanteYRango(UUID practicanteId, LocalDate desde, LocalDate hasta) {
        return jpaRepository.findByPracticanteIdAndFechaBetweenOrderByFechaDesc(practicanteId, desde, hasta).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CalendarioSiembra> buscarAbiertosHastaFecha(LocalDate fechaLimite) {
        return jpaRepository.findByDiaCerradoFalseAndFechaLessThanEqual(fechaLimite).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    private void sincronizarReflexiones(CalendarioSiembraJpaEntity entity, List<Reflexion> deseadas) {
        if (entity.getReflexiones() == null) {
            entity.setReflexiones(new ArrayList<>());
        }
        Set<UUID> idsDeseados = deseadas.stream().map(Reflexion::getId).collect(Collectors.toSet());
        entity.getReflexiones().removeIf(existente -> !idsDeseados.contains(existente.getId()));

        Set<UUID> idsExistentes = entity.getReflexiones().stream()
                .map(ReflexionJpaEntity::getId)
                .collect(Collectors.toSet());

        for (Reflexion reflexion : deseadas) {
            if (!idsExistentes.contains(reflexion.getId())) {
                entity.getReflexiones().add(new ReflexionJpaEntity(
                        reflexion.getId(), entity, reflexion.getPregunta(), reflexion.getRespuesta()
                ));
            }
        }
    }

    private CalendarioSiembra toDomain(CalendarioSiembraJpaEntity entity) {
        List<Recordatorio> recordatorios = entity.getRecordatorios() != null
                ? entity.getRecordatorios().stream()
                .map(r -> new Recordatorio(r.getId(), r.getPracticanteId(), r.getTitulo(), r.isCompletado(), r.getFaseDia(), r.getHoraProgramada()))
                .collect(Collectors.toList())
                : List.of();

        List<TareaEnfoque> enfoques = entity.getTareasEnfoque() != null
                ? entity.getTareasEnfoque().stream()
                .map(t -> {
                    List<CicloEnfoque> ciclos = t.getCiclos() != null
                            ? t.getCiclos().stream()
                            .map(c -> new CicloEnfoque(c.getId(), c.getHoraInicio(), c.getHoraFin(), c.getEstado(), c.getDuracionMinutos(), c.getTipo()))
                            .collect(Collectors.toList())
                            : List.of();
                    return new TareaEnfoque(t.getId(), t.getPracticanteId(), t.getTitulo(), t.isCompletado(), t.getPomodorosEstimados(), ciclos, t.getFaseDia(), t.getHoraProgramada());
                }).collect(Collectors.toList())
                : List.of();

        Map<UUID, EjecucionRutinaDiariaJpaEntity> ejecucionesDia = (entity.getRutinasDiarias() != null && !entity.getRutinasDiarias().isEmpty())
                ? ejecucionRutinaRepository.findByPracticanteIdAndFecha(entity.getPracticanteId(), entity.getFecha()).stream()
                .collect(Collectors.toMap(EjecucionRutinaDiariaJpaEntity::getRutinaId, Function.identity(), (a, b) -> a))
                : Map.of();

        List<RutinaDiaria> rutinas = entity.getRutinasDiarias() != null
                ? entity.getRutinasDiarias().stream()
                .map(r -> {
                    EjecucionRutinaDiariaJpaEntity ej = ejecucionesDia.get(r.getId());
                    int seriesDia = ej != null ? ej.getSeriesCompletadas() : 0;
                    String faseDia = ej != null ? ej.getFaseDia() : r.getFaseDia();
                    String horaDia = ej != null ? ej.getHoraProgramada() : r.getHoraProgramada();
                    return new RutinaDiaria(r.getId(), r.getPracticanteId(), r.getTitulo(), r.getSeriesTotales(), seriesDia, faseDia, horaDia);
                }).collect(Collectors.toList())
                : List.of();

        List<Reflexion> reflexiones = entity.getReflexiones() != null
                ? entity.getReflexiones().stream()
                .map(r -> new Reflexion(r.getId(), r.getPregunta(), r.getRespuesta()))
                .collect(Collectors.toList())
                : List.of();

        return new CalendarioSiembra(
                entity.getId(),
                entity.getPracticanteId(),
                entity.getFecha(),
                recordatorios,
                enfoques,
                rutinas,
                reflexiones,
                entity.isDiaCerrado()
        );
    }
}

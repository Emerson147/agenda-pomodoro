package com.emersondev.agendahunter;

import com.emersondev.agendahunter.application.usecase.planificacion.ObtenerAgendaDiaUseCase;
import com.emersondev.agendahunter.domain.exception.DomainException;
import com.emersondev.agendahunter.domain.model.*;
import com.emersondev.agendahunter.domain.repository.CalendarioSiembraRepository;
import com.emersondev.agendahunter.infrastructure.persistence.planificacion.CalendarioSiembraJpaEntity;
import com.emersondev.agendahunter.infrastructure.persistence.planificacion.PlanificacionRepositoryAdapter;
import com.emersondev.agendahunter.infrastructure.persistence.planificacion.ReflexionJpaEntity;
import com.emersondev.agendahunter.infrastructure.persistence.planificacion.SpringDataPlanificacionRepository;
import com.emersondev.agendahunter.infrastructure.persistence.recordatorio.RecordatorioJpaEntity;
import com.emersondev.agendahunter.infrastructure.persistence.recordatorio.SpringDataRecordatorioRepository;
import com.emersondev.agendahunter.infrastructure.persistence.rutinadiaria.RutinaDiariaJpaEntity;
import com.emersondev.agendahunter.infrastructure.persistence.rutinadiaria.SpringDataEjecucionRutinaDiariaRepository;
import com.emersondev.agendahunter.infrastructure.persistence.rutinadiaria.SpringDataRutinaDiariaRepository;
import com.emersondev.agendahunter.infrastructure.persistence.tareaenfoque.SpringDataTareaEnfoqueRepository;
import com.emersondev.agendahunter.infrastructure.persistence.tareaenfoque.TareaEnfoqueJpaEntity;
import com.emersondev.agendahunter.infrastructure.web.planificacion.AgendaDTO;
import com.emersondev.agendahunter.infrastructure.web.recordatorio.RecordatorioDTO;
import com.emersondev.agendahunter.infrastructure.web.rutinadiaria.RutinaDiariaDTO;
import com.emersondev.agendahunter.infrastructure.web.tareaenfoque.TareaEnfoqueDTO;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class Phase3ArchitectureAndMappingTest {

    @Test
    void domainEncapsulationPreventsExternalListMutationAndDoubleTransitions() {
        UUID userId = UUID.randomUUID();
        CalendarioSiembra cal = new CalendarioSiembra(userId, LocalDate.of(2026, 11, 27));

        assertThrows(UnsupportedOperationException.class, () -> cal.getRecordatorios().add(null));
        assertThrows(UnsupportedOperationException.class, () -> cal.getTareasEnfoque().add(null));
        assertThrows(UnsupportedOperationException.class, () -> cal.getRutinasDiarias().add(null));
        assertThrows(UnsupportedOperationException.class, () -> cal.getReflexiones().add(null));

        Recordatorio rec = new Recordatorio(UUID.randomUUID(), userId, "Enviar mail", false, null, null);
        rec.completar();
        DomainException recEx = assertThrows(DomainException.class, rec::completar);
        assertEquals(DomainException.Tipo.CONFLICT, recEx.getTipo());

        Idea idea = new Idea(userId, "Crear modo oscuro");
        idea.procesar();
        DomainException ideaEx = assertThrows(DomainException.class, idea::procesar);
        assertEquals(DomainException.Tipo.CONFLICT, ideaEx.getTipo());
    }

    @Test
    void agendaDtoAndResourceDtosExposeDiaCerradoReflexionesAndProgress() {
        UUID userId = UUID.randomUUID();
        LocalDate fecha = LocalDate.of(2026, 11, 27);
        Clock t0 = Clock.fixed(Instant.parse("2026-11-27T09:00:00Z"), ZoneOffset.UTC);
        Clock t25 = Clock.fixed(Instant.parse("2026-11-27T09:25:00Z"), ZoneOffset.UTC);

        Recordatorio rec = new Recordatorio(UUID.randomUUID(), userId, "Comprar café", true, "MANANA", "08:30");
        TareaEnfoque tarea = new TareaEnfoque(UUID.randomUUID(), userId, "Refactor JPA", false, 3, new ArrayList<>(), "MANANA", "09:00");
        tarea.iniciarCiclo(25, TipoCiclo.ENFOQUE, t0);
        tarea.completarCicloActual(t25);
        tarea.iniciarCiclo(25, TipoCiclo.ENFOQUE, t25);

        RutinaDiaria rutina = new RutinaDiaria(UUID.randomUUID(), userId, "Meditar", 2, 1, "NOCHE", "21:00");

        CalendarioSiembra cal = new CalendarioSiembra(userId, fecha);
        cal.agregarRecordatorio(rec);
        cal.agregarTareaEnfoque(tarea);
        cal.agregarRutinaDiaria(rutina);
        cal.cerrarDia(List.of(new Reflexion("¿Qué logré hoy?", "Terminé Fase 3")));

        CalendarioSiembraRepository calRepo = mock(CalendarioSiembraRepository.class);
        when(calRepo.buscarPorPracticanteIdYFecha(userId, fecha)).thenReturn(Optional.of(cal));
        Optional<CalendarioSiembra> fetched = new ObtenerAgendaDiaUseCase(calRepo).ejecutar(userId, fecha);
        assertTrue(fetched.isPresent());

        AgendaDTO dto = AgendaDTO.from(fetched.get());
        assertTrue(dto.isDiaCerrado());
        assertEquals(1, dto.getReflexiones().size());
        assertEquals("Terminé Fase 3", dto.getReflexiones().get(0).getRespuesta());
        assertEquals(3, dto.getItems().size());

        var enfoqueItem = dto.getItems().stream().filter(i -> "ENFOQUE".equals(i.getTipo())).findFirst().orElseThrow();
        assertEquals(3, enfoqueItem.getPomodorosEstimados());
        assertEquals(1, enfoqueItem.getPomodorosReales());
        assertEquals(Boolean.TRUE, enfoqueItem.getCicloEnCurso());

        var rutinaItem = dto.getItems().stream().filter(i -> "RUTINA".equals(i.getTipo())).findFirst().orElseThrow();
        assertEquals(2, rutinaItem.getSeriesTotales());
        assertEquals(1, rutinaItem.getSeriesCompletadas());
        assertFalse(rutinaItem.isCompletado());

        assertEquals("Comprar café", RecordatorioDTO.from(rec).titulo());
        assertFalse(RutinaDiariaDTO.from(rutina).completada());
        TareaEnfoqueDTO tareaDto = TareaEnfoqueDTO.from(tarea);
        assertEquals(1, tareaDto.pomodorosReales());
        assertTrue(tareaDto.cicloEnCurso());
        assertEquals(2, tareaDto.ciclos().size());
    }

    @Test
    void planificacionAdapterUsesEntityReferencesAndSyncsReflexionesInPlace() {
        SpringDataPlanificacionRepository planRepo = mock(SpringDataPlanificacionRepository.class);
        SpringDataRecordatorioRepository recRepo = mock(SpringDataRecordatorioRepository.class);
        SpringDataTareaEnfoqueRepository tareaRepo = mock(SpringDataTareaEnfoqueRepository.class);
        SpringDataRutinaDiariaRepository rutRepo = mock(SpringDataRutinaDiariaRepository.class);
        SpringDataEjecucionRutinaDiariaRepository ejRepo = mock(SpringDataEjecucionRutinaDiariaRepository.class);

        UUID userId = UUID.randomUUID();
        LocalDate fecha = LocalDate.of(2026, 11, 27);
        Recordatorio rec = new Recordatorio(UUID.randomUUID(), userId, "R1", false, null, null);
        Reflexion existingRef = new Reflexion(UUID.randomUUID(), "P1", "R1");
        Reflexion newRef = new Reflexion(UUID.randomUUID(), "P2", "R2");

        CalendarioSiembra cal = new CalendarioSiembra(
                UUID.randomUUID(), userId, fecha,
                List.of(rec), List.of(), List.of(),
                List.of(existingRef, newRef), true
        );

        CalendarioSiembraJpaEntity existingEntity = new CalendarioSiembraJpaEntity();
        existingEntity.setId(cal.getId());
        ReflexionJpaEntity existingRefEntity = new ReflexionJpaEntity(existingRef.getId(), existingEntity, "P1", "R1");
        existingEntity.setReflexiones(new ArrayList<>(List.of(existingRefEntity)));

        when(planRepo.findById(cal.getId())).thenReturn(Optional.of(existingEntity));
        when(recRepo.getReferenceById(rec.getId())).thenReturn(new RecordatorioJpaEntity());

        PlanificacionRepositoryAdapter adapter = new PlanificacionRepositoryAdapter(planRepo, recRepo, tareaRepo, rutRepo, ejRepo);
        adapter.guardar(cal);

        verify(recRepo).getReferenceById(rec.getId());
        verify(planRepo).save(existingEntity);
        assertEquals(2, existingEntity.getReflexiones().size());
        assertSame(existingRefEntity, existingEntity.getReflexiones().get(0));
    }
}

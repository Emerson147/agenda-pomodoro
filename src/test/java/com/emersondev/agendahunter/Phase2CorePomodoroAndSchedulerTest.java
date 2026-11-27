package com.emersondev.agendahunter;

import com.emersondev.agendahunter.application.usecase.planificacion.CerrarDiaUseCase;
import com.emersondev.agendahunter.application.usecase.planificacion.CerrarDiasGlobalUseCase;
import com.emersondev.agendahunter.application.usecase.rutinadiaria.MarcarSerieCompletadaUseCase;
import com.emersondev.agendahunter.application.usecase.tareaenfoque.CompletarCicloActualUseCase;
import com.emersondev.agendahunter.application.usecase.tareaenfoque.CompletarTareaEnfoqueUseCase;
import com.emersondev.agendahunter.application.usecase.tareaenfoque.IniciarCicloUseCase;
import com.emersondev.agendahunter.application.usecase.tareaenfoque.InterrumpirCicloActualUseCase;
import com.emersondev.agendahunter.domain.exception.DomainException;
import com.emersondev.agendahunter.domain.model.*;
import com.emersondev.agendahunter.domain.repository.CalendarioSiembraRepository;
import com.emersondev.agendahunter.domain.repository.PracticanteRepository;
import com.emersondev.agendahunter.domain.repository.RutinaDiariaRepository;
import com.emersondev.agendahunter.domain.repository.TareaEnfoqueRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class Phase2CorePomodoroAndSchedulerTest {

    @Test
    void pomodoroStateMachineValidatesDurationConcurrencyInterruptAndTaskCompletion() {
        UUID userId = UUID.randomUUID();
        Clock t0 = Clock.fixed(Instant.parse("2026-11-27T10:00:00Z"), ZoneOffset.UTC);
        Clock t10 = Clock.fixed(Instant.parse("2026-11-27T10:10:00Z"), ZoneOffset.UTC);
        Clock t25 = Clock.fixed(Instant.parse("2026-11-27T10:25:00Z"), ZoneOffset.UTC);

        TareaEnfoque tarea = new TareaEnfoque(UUID.randomUUID(), userId, "Diseñar API", false, 2, new ArrayList<>(), null, null);

        // 1. Duration <= 0 is rejected (prevents instant completion exploit)
        assertThrows(DomainException.class, () -> tarea.iniciarCiclo(0, TipoCiclo.ENFOQUE, t0));
        assertThrows(DomainException.class, () -> tarea.iniciarCiclo(-5, TipoCiclo.ENFOQUE, t0));

        // 2. Start cycle and reject concurrent cycle on same task
        tarea.iniciarCiclo(25, TipoCiclo.ENFOQUE, t0);
        assertTrue(tarea.tieneCicloEnCurso());
        DomainException concurrentEx = assertThrows(DomainException.class,
                () -> tarea.iniciarCiclo(25, TipoCiclo.ENFOQUE, t10));
        assertEquals(DomainException.Tipo.CONFLICT, concurrentEx.getTipo());

        // 3. Cannot complete cycle early or complete task while cycle is active
        assertThrows(DomainException.class, () -> tarea.completarCicloActual(t10));
        assertThrows(DomainException.class, tarea::completar);

        // 4. Complete cycle at exact duration
        tarea.completarCicloActual(t25);
        assertFalse(tarea.tieneCicloEnCurso());
        assertEquals(1, tarea.pomodorosEnfoqueCompletados());
        assertEquals(EstadoCiclo.COMPLETADO, tarea.getCiclos().get(0).getEstado());

        // 5. Start second cycle and interrupt it via InterrumpirCicloActualUseCase
        TareaEnfoqueRepository repo = mock(TareaEnfoqueRepository.class);
        when(repo.buscarPorId(tarea.getId())).thenReturn(Optional.of(tarea));

        new IniciarCicloUseCase(repo, t25).ejecutar(userId, tarea.getId(), 25, TipoCiclo.ENFOQUE);
        assertTrue(tarea.tieneCicloEnCurso());

        // Cross-task active cycle check blocks starting another cycle
        when(repo.existeCicloEnCursoParaPracticante(userId)).thenReturn(true);
        TareaEnfoque otraTarea = new TareaEnfoque(UUID.randomUUID(), userId, "Otra", false, 1, new ArrayList<>(), null, null);
        when(repo.buscarPorId(otraTarea.getId())).thenReturn(Optional.of(otraTarea));
        DomainException crossTaskEx = assertThrows(DomainException.class,
                () -> new IniciarCicloUseCase(repo, t25).ejecutar(userId, otraTarea.getId(), 25, TipoCiclo.ENFOQUE));
        assertEquals(DomainException.Tipo.CONFLICT, crossTaskEx.getTipo());

        // Interrupting active cycle transitions to INTERRUMPIDO and allows completing the task
        new InterrumpirCicloActualUseCase(repo, t25).ejecutar(userId, tarea.getId());
        assertEquals(EstadoCiclo.INTERRUMPIDO, tarea.getCiclos().get(1).getEstado());
        assertEquals(1, tarea.pomodorosEnfoqueCompletados());

        new CompletarTareaEnfoqueUseCase(repo).ejecutar(userId, tarea.getId());
        assertTrue(tarea.isCompletado());

        // Cannot start new cycle on already completed task
        when(repo.existeCicloEnCursoParaPracticante(userId)).thenReturn(false);
        assertThrows(DomainException.class,
                () -> new IniciarCicloUseCase(repo, t25).ejecutar(userId, tarea.getId(), 25, TipoCiclo.ENFOQUE));
    }

    @Test
    void cerrarDiasGlobalRespectsUserTimezonesAndClosesYesterdayNotToday() {
        // 2026-11-28 02:00 UTC:
        // - Asia/Tokyo (UTC+9): 2026-11-28 11:00 -> 2026-11-27 MUST be closed
        // - America/Lima (UTC-5): 2026-11-27 21:00 -> 2026-11-27 MUST stay open, 2026-11-26 MUST be closed
        Clock fixedUtc = Clock.fixed(Instant.parse("2026-11-28T02:00:00Z"), ZoneOffset.UTC);

        Practicante tokyoUser = new Practicante(UUID.randomUUID(), "Kenji", "kenji@test.com", "pw", "Asia/Tokyo");
        Practicante limaUser = new Practicante(UUID.randomUUID(), "Ana", "ana@test.com", "pw", "America/Lima");

        CalendarioSiembra tokyoNov27 = new CalendarioSiembra(tokyoUser.getId(), LocalDate.of(2026, 11, 27));
        CalendarioSiembra limaNov27 = new CalendarioSiembra(limaUser.getId(), LocalDate.of(2026, 11, 27));
        CalendarioSiembra limaNov26 = new CalendarioSiembra(limaUser.getId(), LocalDate.of(2026, 11, 26));

        CalendarioSiembraRepository calRepo = mock(CalendarioSiembraRepository.class);
        PracticanteRepository pracRepo = mock(PracticanteRepository.class);

        when(calRepo.buscarAbiertosHastaFecha(LocalDate.of(2026, 11, 29)))
                .thenReturn(List.of(tokyoNov27, limaNov27, limaNov26));
        when(pracRepo.buscarPorIds(any())).thenReturn(List.of(tokyoUser, limaUser));

        int cerrados = new CerrarDiasGlobalUseCase(calRepo, pracRepo, fixedUtc).ejecutar();

        assertEquals(2, cerrados);
        assertTrue(tokyoNov27.isDiaCerrado());
        assertTrue(limaNov26.isDiaCerrado());
        assertFalse(limaNov27.isDiaCerrado());
        verify(calRepo, times(2)).guardar(any());

        // Manual close rejects future date in user's local timezone
        when(pracRepo.buscarPorId(limaUser.getId())).thenReturn(Optional.of(limaUser));
        CerrarDiaUseCase cerrarManual = new CerrarDiaUseCase(calRepo, pracRepo, fixedUtc);
        assertThrows(DomainException.class,
                () -> cerrarManual.ejecutar(limaUser.getId(), LocalDate.of(2026, 11, 28), List.of()));

        // Legacy invalid timezone falls back cleanly to America/Lima
        Practicante corruptTz = new Practicante(UUID.randomUUID(), "Legacy", "legacy@test.com", "pw", "America/Peru/Lima");
        assertEquals(ZoneId.of("America/Lima"), corruptTz.resolverZonaHoraria());
    }

    @Test
    void rutinaDiariaTracksIndependentDailyProgressAndBlocksClosedDay() {
        UUID userId = UUID.randomUUID();
        RutinaDiaria rutina = new RutinaDiaria(UUID.randomUUID(), userId, "Flexiones", 2, 0, null, null);
        LocalDate dia1 = LocalDate.of(2026, 11, 27);
        LocalDate dia2 = LocalDate.of(2026, 11, 28);

        RutinaDiariaRepository rutRepo = mock(RutinaDiariaRepository.class);
        CalendarioSiembraRepository calRepo = mock(CalendarioSiembraRepository.class);
        PracticanteRepository pracRepo = mock(PracticanteRepository.class);
        Clock clock = Clock.fixed(Instant.parse("2026-11-27T15:00:00Z"), ZoneOffset.UTC);

        Map<LocalDate, EjecucionRutinaDiaria> store = new HashMap<>();
        when(rutRepo.buscarPorId(rutina.getId())).thenReturn(Optional.of(rutina));
        when(rutRepo.buscarEjecucionDiaria(eq(rutina.getId()), any()))
                .thenAnswer(inv -> Optional.ofNullable(store.get(inv.getArgument(1))));
        doAnswer(inv -> {
            EjecucionRutinaDiaria ej = inv.getArgument(0);
            store.put(ej.getFecha(), ej);
            return null;
        }).when(rutRepo).guardarEjecucionDiaria(any());
        when(calRepo.buscarPorPracticanteIdYFecha(eq(userId), any())).thenReturn(Optional.empty());

        MarcarSerieCompletadaUseCase useCase = new MarcarSerieCompletadaUseCase(rutRepo, calRepo, pracRepo, clock);

        // Complete 2/2 on Day 1 -> 3rd attempt on Day 1 throws CONFLICT
        useCase.ejecutar(userId, rutina.getId(), dia1);
        useCase.ejecutar(userId, rutina.getId(), dia1);
        assertEquals(2, store.get(dia1).getSeriesCompletadas());
        assertThrows(DomainException.class, () -> useCase.ejecutar(userId, rutina.getId(), dia1));

        // Day 2 starts fresh at 0 and succeeds without touching Day 1
        useCase.ejecutar(userId, rutina.getId(), dia2);
        assertEquals(1, store.get(dia2).getSeriesCompletadas());
        assertEquals(2, store.get(dia1).getSeriesCompletadas());

        // Closed day blocks marking series
        CalendarioSiembra cerrado = new CalendarioSiembra(userId, dia2);
        cerrado.cerrarDia(List.of());
        when(calRepo.buscarPorPracticanteIdYFecha(userId, dia2)).thenReturn(Optional.of(cerrado));
        DomainException closedEx = assertThrows(DomainException.class,
                () -> useCase.ejecutar(userId, rutina.getId(), dia2));
        assertEquals(DomainException.Tipo.CONFLICT, closedEx.getTipo());
    }
}

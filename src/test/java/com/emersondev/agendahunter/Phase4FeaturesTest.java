package com.emersondev.agendahunter;

import com.emersondev.agendahunter.application.usecase.idea.ConvertirIdeaUseCase;
import com.emersondev.agendahunter.application.usecase.idea.EliminarIdeaUseCase;
import com.emersondev.agendahunter.application.usecase.planificacion.DesplanificarItemUseCase;
import com.emersondev.agendahunter.application.usecase.planificacion.ObtenerHistorialAgendaUseCase;
import com.emersondev.agendahunter.application.usecase.practicante.ActualizarPerfilUseCase;
import com.emersondev.agendahunter.application.usecase.recordatorio.GestionarRecordatorioUseCase;
import com.emersondev.agendahunter.application.usecase.rutinadiaria.GestionarRutinaDiariaUseCase;
import com.emersondev.agendahunter.application.usecase.tareaenfoque.GestionarTareaEnfoqueUseCase;
import com.emersondev.agendahunter.domain.exception.DomainException;
import com.emersondev.agendahunter.domain.model.*;
import com.emersondev.agendahunter.domain.repository.*;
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

class Phase4FeaturesTest {

    @Test
    void cicloActivoCalculatesRemainingSecondsAndDeleteBlocksRunningCycle() {
        UUID userId = UUID.randomUUID();
        UUID otherId = UUID.randomUUID();
        Clock t0 = Clock.fixed(Instant.parse("2026-11-27T10:00:00Z"), ZoneOffset.UTC);
        Clock t10 = Clock.fixed(Instant.parse("2026-11-27T10:10:00Z"), ZoneOffset.UTC);

        TareaEnfoque tarea = new TareaEnfoque(UUID.randomUUID(), userId, "Implementar OAuth", false, 3, new ArrayList<>(), null, null);
        tarea.iniciarCiclo(25, TipoCiclo.ENFOQUE, t0);

        TareaEnfoqueRepository repo = mock(TareaEnfoqueRepository.class);
        when(repo.buscarConCicloEnCurso(userId)).thenReturn(Optional.of(tarea));
        when(repo.buscarPorId(tarea.getId())).thenReturn(Optional.of(tarea));

        GestionarTareaEnfoqueUseCase useCase = new GestionarTareaEnfoqueUseCase(repo, t10);

        var activo = useCase.obtenerCicloActivo(userId).orElseThrow();
        assertEquals(tarea.getId(), activo.tareaId());
        assertEquals(15 * 60, activo.segundosRestantes());

        // Cannot delete while cycle is active
        DomainException activeEx = assertThrows(DomainException.class, () -> useCase.eliminar(userId, tarea.getId()));
        assertEquals(DomainException.Tipo.CONFLICT, activeEx.getTipo());
        verify(repo, never()).eliminar(any());

        // Foreign user cannot update or delete
        DomainException idorEx = assertThrows(DomainException.class, () -> useCase.actualizar(otherId, tarea.getId(), "Hack", 1));
        assertEquals(DomainException.Tipo.FORBIDDEN, idorEx.getTipo());

        // Interrupt cycle -> delete succeeds
        tarea.interrumpirCicloActual(t10);
        useCase.eliminar(userId, tarea.getId());
        verify(repo).eliminar(tarea.getId());
    }

    @Test
    void desplanificarAndHistorialEnforceClosedDayAndDateRangeLimits() {
        UUID userId = UUID.randomUUID();
        LocalDate fecha = LocalDate.of(2026, 11, 27);
        Recordatorio rec = new Recordatorio(UUID.randomUUID(), userId, "Llamar banco", false, null, null);

        CalendarioSiembra cal = new CalendarioSiembra(userId, fecha);
        cal.agregarRecordatorio(rec);

        CalendarioSiembraRepository calRepo = mock(CalendarioSiembraRepository.class);
        when(calRepo.buscarPorPracticanteIdYFecha(userId, fecha)).thenReturn(Optional.of(cal));

        DesplanificarItemUseCase desplanificar = new DesplanificarItemUseCase(calRepo);
        desplanificar.ejecutar(userId, fecha, "recordatorio", rec.getId());
        assertTrue(cal.getRecordatorios().isEmpty());
        verify(calRepo).guardar(cal);

        // Removing again throws NOT_FOUND
        DomainException notFound = assertThrows(DomainException.class,
                () -> desplanificar.ejecutar(userId, fecha, "RECORDATORIO", rec.getId()));
        assertEquals(DomainException.Tipo.NOT_FOUND, notFound.getTipo());

        // Removing on closed day throws CONFLICT
        cal.cerrarDia(List.of());
        DomainException closedEx = assertThrows(DomainException.class,
                () -> desplanificar.ejecutar(userId, fecha, "RECORDATORIO", rec.getId()));
        assertEquals(DomainException.Tipo.CONFLICT, closedEx.getTipo());

        // Historial range validation
        ObtenerHistorialAgendaUseCase historial = new ObtenerHistorialAgendaUseCase(calRepo);
        assertThrows(DomainException.class, () -> historial.ejecutar(userId, fecha, fecha.minusDays(1)));
        assertThrows(DomainException.class, () -> historial.ejecutar(userId, fecha.minusDays(91), fecha));

        when(calRepo.buscarPorPracticanteYRango(userId, fecha.minusDays(7), fecha)).thenReturn(List.of(cal));
        assertEquals(1, historial.ejecutar(userId, fecha.minusDays(7), fecha).size());
    }

    @Test
    void actualizarPerfilValidatesIanaTimezone() {
        Practicante user = new Practicante(UUID.randomUUID(), "Emerson", "emerson@test.com", "pw");
        PracticanteRepository repo = mock(PracticanteRepository.class);
        when(repo.buscarPorId(user.getId())).thenReturn(Optional.of(user));

        ActualizarPerfilUseCase useCase = new ActualizarPerfilUseCase(repo);

        // Invalid timezone rejected
        assertThrows(DomainException.class, () -> useCase.ejecutar(user.getId(), null, "America/Peru/Lima"));
        assertThrows(DomainException.class, () -> useCase.ejecutar(user.getId(), null, null));
        verify(repo, never()).guardar(any());

        // Valid update persisted
        Practicante updated = useCase.ejecutar(user.getId(), "Emerson Dev", "America/Argentina/Buenos_Aires");
        assertEquals("Emerson Dev", updated.getNombre());
        assertEquals("America/Argentina/Buenos_Aires", updated.getZonaHoraria());
        verify(repo).guardar(user);
    }

    @Test
    void convertirIdeaAndCrudRespectOwnershipAndPreventDoubleConversion() {
        UUID userId = UUID.randomUUID();
        UUID attackerId = UUID.randomUUID();
        Idea idea = new Idea(userId, "Refactorizar módulo de reportes");

        IdeaRepository ideaRepo = mock(IdeaRepository.class);
        RecordatorioRepository recRepo = mock(RecordatorioRepository.class);
        TareaEnfoqueRepository tareaRepo = mock(TareaEnfoqueRepository.class);
        RutinaDiariaRepository rutRepo = mock(RutinaDiariaRepository.class);
        when(ideaRepo.buscarPorId(idea.getId())).thenReturn(Optional.of(idea));

        ConvertirIdeaUseCase convertir = new ConvertirIdeaUseCase(ideaRepo, recRepo, tareaRepo, rutRepo);

        // Attacker blocked
        DomainException idorEx = assertThrows(DomainException.class,
                () -> convertir.ejecutar(attackerId, idea.getId(), "ENFOQUE", 2, null));
        assertEquals(DomainException.Tipo.FORBIDDEN, idorEx.getTipo());

        // Valid conversion creates task and marks idea processed
        var result = convertir.ejecutar(userId, idea.getId(), "enfoque", 3, null);
        assertEquals("ENFOQUE", result.tipo());
        assertNotNull(result.itemId());
        assertTrue(idea.isProcesada());
        verify(tareaRepo).guardar(any(TareaEnfoque.class));
        verify(ideaRepo).guardar(idea);

        // Double conversion rejected
        DomainException dupEx = assertThrows(DomainException.class,
                () -> convertir.ejecutar(userId, idea.getId(), "RECORDATORIO", null, null));
        assertEquals(DomainException.Tipo.CONFLICT, dupEx.getTipo());

        // Eliminar idea enforces ownership
        EliminarIdeaUseCase eliminarIdea = new EliminarIdeaUseCase(ideaRepo);
        assertThrows(DomainException.class, () -> eliminarIdea.ejecutar(attackerId, idea.getId()));
        eliminarIdea.ejecutar(userId, idea.getId());
        verify(ideaRepo).eliminar(idea.getId());

        // Recordatorio & Rutina CRUD updates
        Recordatorio rec = new Recordatorio(UUID.randomUUID(), userId, "Viejo", false, null, null);
        when(recRepo.buscarPorId(rec.getId())).thenReturn(Optional.of(rec));
        GestionarRecordatorioUseCase recUc = new GestionarRecordatorioUseCase(recRepo);
        assertEquals("Nuevo", recUc.actualizar(userId, rec.getId(), "  Nuevo  ").getTitulo());
        assertThrows(DomainException.class, () -> recUc.eliminar(attackerId, rec.getId()));

        RutinaDiaria rut = new RutinaDiaria(UUID.randomUUID(), userId, "Leer", 1, 0, null, null);
        when(rutRepo.buscarPorId(rut.getId())).thenReturn(Optional.of(rut));
        GestionarRutinaDiariaUseCase rutUc = new GestionarRutinaDiariaUseCase(rutRepo);
        assertEquals(4, rutUc.actualizar(userId, rut.getId(), "Leer 20m", 4).getSeriesTotales());
        assertThrows(DomainException.class, () -> rutUc.eliminar(attackerId, rut.getId()));
    }
}

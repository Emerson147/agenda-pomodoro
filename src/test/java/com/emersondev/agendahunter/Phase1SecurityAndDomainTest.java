package com.emersondev.agendahunter;

import com.emersondev.agendahunter.application.usecase.planificacion.PlanificarRecordatorioUseCase;
import com.emersondev.agendahunter.application.usecase.planificacion.PlanificarRutinaDiariaUseCase;
import com.emersondev.agendahunter.application.usecase.planificacion.PlanificarTareaEnfoqueUseCase;
import com.emersondev.agendahunter.application.usecase.recordatorio.CompletarRecordatorioUseCase;
import com.emersondev.agendahunter.application.usecase.rutinadiaria.MarcarSerieCompletadaUseCase;
import com.emersondev.agendahunter.application.usecase.tareaenfoque.CompletarCicloActualUseCase;
import com.emersondev.agendahunter.application.usecase.tareaenfoque.IniciarCicloUseCase;
import com.emersondev.agendahunter.domain.exception.DomainException;
import com.emersondev.agendahunter.domain.model.*;
import com.emersondev.agendahunter.domain.repository.*;
import com.emersondev.agendahunter.infrastructure.config.security.JwtAuthenticationFilter;
import com.emersondev.agendahunter.infrastructure.config.security.JwtService;
import com.emersondev.agendahunter.infrastructure.config.security.PracticanteUserDetails;
import com.emersondev.agendahunter.infrastructure.persistence.practicante.PracticanteJpaEntity;
import com.emersondev.agendahunter.infrastructure.persistence.practicante.SpringDataPracticanteRepository;
import com.emersondev.agendahunter.infrastructure.persistence.refreshtoken.RefreshTokenJpaEntity;
import com.emersondev.agendahunter.infrastructure.persistence.refreshtoken.RefreshTokenService;
import com.emersondev.agendahunter.infrastructure.persistence.refreshtoken.SpringDataRefreshTokenRepository;
import com.emersondev.agendahunter.infrastructure.web.config.GlobalExceptionHandler;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class Phase1SecurityAndDomainTest {

    private static final String TEST_SECRET = "3cfa76ef14937c1c0ea519f8fc057a80fcd04a7420f8e8bcd0a75678eb178bcf";

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void idorMutationsThrowForbiddenAndDoNotSave() {
        UUID ownerId = UUID.randomUUID();
        UUID attackerId = UUID.randomUUID();

        Recordatorio rec = new Recordatorio(UUID.randomUUID(), ownerId, "Llamar", false, null, null);
        RecordatorioRepository recRepo = mock(RecordatorioRepository.class);
        when(recRepo.buscarPorId(rec.getId())).thenReturn(Optional.of(rec));

        DomainException recEx = assertThrows(DomainException.class,
                () -> new CompletarRecordatorioUseCase(recRepo).ejecutar(attackerId, rec.getId()));
        assertEquals(DomainException.Tipo.FORBIDDEN, recEx.getTipo());
        verify(recRepo, never()).guardar(any());

        RutinaDiaria rut = new RutinaDiaria(UUID.randomUUID(), ownerId, "Leer", 3, 0, null, null);
        RutinaDiariaRepository rutRepo = mock(RutinaDiariaRepository.class);
        when(rutRepo.buscarPorId(rut.getId())).thenReturn(Optional.of(rut));

        DomainException rutEx = assertThrows(DomainException.class,
                () -> new MarcarSerieCompletadaUseCase(
                        rutRepo,
                        mock(CalendarioSiembraRepository.class),
                        mock(PracticanteRepository.class),
                        java.time.Clock.systemUTC()
                ).ejecutar(attackerId, rut.getId()));
        assertEquals(DomainException.Tipo.FORBIDDEN, rutEx.getTipo());
        verify(rutRepo, never()).guardarEjecucionDiaria(any());

        TareaEnfoque tarea = new TareaEnfoque(UUID.randomUUID(), ownerId, "Estudiar", false, 2, new ArrayList<>(), null, null);
        TareaEnfoqueRepository tareaRepo = mock(TareaEnfoqueRepository.class);
        when(tareaRepo.buscarPorId(tarea.getId())).thenReturn(Optional.of(tarea));

        DomainException initEx = assertThrows(DomainException.class,
                () -> new IniciarCicloUseCase(tareaRepo).ejecutar(attackerId, tarea.getId(), 25, TipoCiclo.ENFOQUE));
        assertEquals(DomainException.Tipo.FORBIDDEN, initEx.getTipo());

        DomainException compEx = assertThrows(DomainException.class,
                () -> new CompletarCicloActualUseCase(tareaRepo).ejecutar(attackerId, tarea.getId()));
        assertEquals(DomainException.Tipo.FORBIDDEN, compEx.getTipo());
        verify(tareaRepo, never()).guardar(any());
    }

    @Test
    void planificarDoesNotMutateOrPersistWhenOwnershipOrAntiBurnoutFails() {
        UUID ownerId = UUID.randomUUID();
        UUID attackerId = UUID.randomUUID();
        LocalDate fecha = LocalDate.of(2026, 11, 27);

        Recordatorio rec = new Recordatorio(UUID.randomUUID(), ownerId, "Pagar luz", false, "MANANA", "08:00");
        RecordatorioRepository recRepo = mock(RecordatorioRepository.class);
        CalendarioSiembraRepository calRepo = mock(CalendarioSiembraRepository.class);
        when(recRepo.buscarPorId(rec.getId())).thenReturn(Optional.of(rec));

        DomainException ex = assertThrows(DomainException.class, () ->
                new PlanificarRecordatorioUseCase(recRepo, calRepo)
                        .ejecutar(attackerId, rec.getId(), fecha, "NOCHE", "23:00"));
        assertEquals(DomainException.Tipo.FORBIDDEN, ex.getTipo());
        assertEquals("MANANA", rec.getFaseDia());
        assertEquals("08:00", rec.getHoraProgramada());
        verify(recRepo, never()).guardar(any());
        verify(calRepo, never()).guardar(any());

        // Closed day also rejects without mutating task or routine
        CalendarioSiembra cerrado = new CalendarioSiembra(ownerId, fecha);
        cerrado.cerrarDia(List.of());
        when(calRepo.buscarPorPracticanteIdYFecha(ownerId, fecha)).thenReturn(Optional.of(cerrado));

        TareaEnfoque tarea = new TareaEnfoque(UUID.randomUUID(), ownerId, "Deep work", false, 2, new ArrayList<>(), null, null);
        TareaEnfoqueRepository tareaRepo = mock(TareaEnfoqueRepository.class);
        when(tareaRepo.buscarPorId(tarea.getId())).thenReturn(Optional.of(tarea));

        DomainException closedTareaEx = assertThrows(DomainException.class, () ->
                new PlanificarTareaEnfoqueUseCase(tareaRepo, calRepo)
                        .ejecutar(ownerId, tarea.getId(), fecha, "TARDE", "15:00"));
        assertEquals(DomainException.Tipo.CONFLICT, closedTareaEx.getTipo());
        assertNull(tarea.getFaseDia());
        verify(tareaRepo, never()).guardar(any());

        RutinaDiaria rutina = new RutinaDiaria(UUID.randomUUID(), ownerId, "Correr", 1, 0, null, null);
        RutinaDiariaRepository rutRepo = mock(RutinaDiariaRepository.class);
        when(rutRepo.buscarPorId(rutina.getId())).thenReturn(Optional.of(rutina));

        DomainException closedRutEx = assertThrows(DomainException.class, () ->
                new PlanificarRutinaDiariaUseCase(rutRepo, calRepo)
                        .ejecutar(ownerId, rutina.getId(), fecha, "MANANA", "07:00"));
        assertEquals(DomainException.Tipo.CONFLICT, closedRutEx.getTipo());
        assertNull(rutina.getFaseDia());
        verify(rutRepo, never()).guardar(any());
    }

    @Test
    void jwtFilterSwallowsInvalidTokenAndAuthenticatesValidTokenOnce() throws Exception {
        JwtService jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey", TEST_SECRET);
        ReflectionTestUtils.setField(jwtService, "accessTokenExpiration", 60_000L);

        Practicante practicante = new Practicante(UUID.randomUUID(), "Ana", "ana@test.com", "hashed");
        PracticanteUserDetails userDetails = new PracticanteUserDetails(practicante);
        UserDetailsService uds = mock(UserDetailsService.class);
        when(uds.loadUserByUsername("ana@test.com")).thenReturn(userDetails);

        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService, uds);
        FilterChain chain = mock(FilterChain.class);

        // 1. Malformed token must NOT throw 500; chain continues with empty SecurityContext
        MockHttpServletRequest badReq = new MockHttpServletRequest();
        badReq.addHeader("Authorization", "Bearer not.a.valid.jwt");
        filter.doFilter(badReq, new MockHttpServletResponse(), chain);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(chain, times(1)).doFilter(any(), any());

        // 2. Valid token authenticates cleanly
        String token = jwtService.generateToken(userDetails);
        MockHttpServletRequest goodReq = new MockHttpServletRequest();
        goodReq.addHeader("Authorization", "Bearer " + token);
        filter.doFilter(goodReq, new MockHttpServletResponse(), chain);
        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals("ana@test.com", SecurityContextHolder.getContext().getAuthentication().getName());
    }

    @Test
    void refreshTokenServiceHashesBeforeStorageAndDeletesExpiredToken() {
        SpringDataRefreshTokenRepository tokenRepo = mock(SpringDataRefreshTokenRepository.class);
        SpringDataPracticanteRepository pracRepo = mock(SpringDataPracticanteRepository.class);
        RefreshTokenService service = new RefreshTokenService(tokenRepo, pracRepo);
        ReflectionTestUtils.setField(service, "refreshTokenExpiration", 60_000L);

        UUID userId = UUID.randomUUID();
        PracticanteJpaEntity pracEntity = new PracticanteJpaEntity(userId, "Ana", "ana@test.com", "pw", "America/Lima");
        when(pracRepo.existsById(userId)).thenReturn(true);
        when(pracRepo.getReferenceById(userId)).thenReturn(pracEntity);
        when(tokenRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        String rawToken = service.crearRefreshToken(userId);
        ArgumentCaptor<RefreshTokenJpaEntity> captor = ArgumentCaptor.forClass(RefreshTokenJpaEntity.class);
        verify(tokenRepo).save(captor.capture());
        String storedHash = captor.getValue().getToken();

        assertNotEquals(rawToken, storedHash);
        assertEquals(64, storedHash.length()); // SHA-256 hex

        // Expired token is deleted and throws UNAUTHORIZED
        RefreshTokenJpaEntity expired = RefreshTokenJpaEntity.builder()
                .id(UUID.randomUUID())
                .practicante(pracEntity)
                .token(storedHash)
                .expiryDate(Instant.now().minusSeconds(10))
                .build();
        when(tokenRepo.findByToken(storedHash)).thenReturn(Optional.of(expired));

        DomainException expiredEx = assertThrows(DomainException.class,
                () -> service.validarYExtraerPracticanteId(rawToken));
        assertEquals(DomainException.Tipo.UNAUTHORIZED, expiredEx.getTipo());
        verify(tokenRepo).delete(expired);
    }

    @Test
    void globalExceptionHandlerMapsStatusesAndDoesNotLeakInternalDetails() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        assertEquals(HttpStatus.NOT_FOUND, handler.handleDomainException(DomainException.notFound("x")).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, handler.handleDomainException(DomainException.forbidden("x")).getStatusCode());
        assertEquals(HttpStatus.CONFLICT, handler.handleDomainException(DomainException.conflict("x")).getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, handler.handleDomainException(DomainException.unauthorized("x")).getStatusCode());

        var genericResp = handler.handleGenericException(new RuntimeException("ERROR: duplicate key value violates unique constraint uq_secret"));
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, genericResp.getStatusCode());
        assertFalse(genericResp.getBody().get("error").contains("uq_secret"));
    }
}

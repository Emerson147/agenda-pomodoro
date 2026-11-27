package com.emersondev.agendahunter.infrastructure.config;

import com.emersondev.agendahunter.application.usecase.idea.*;
import com.emersondev.agendahunter.application.usecase.planificacion.*;
import com.emersondev.agendahunter.application.usecase.practicante.ActualizarPerfilUseCase;
import com.emersondev.agendahunter.application.usecase.practicante.ObtenerPerfilUseCase;
import com.emersondev.agendahunter.application.usecase.recordatorio.*;
import com.emersondev.agendahunter.application.usecase.rutinadiaria.*;
import com.emersondev.agendahunter.application.usecase.tareaenfoque.*;
import com.emersondev.agendahunter.domain.repository.*;
import com.emersondev.agendahunter.domain.service.GeneradorPreguntasDiario;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class UseCaseConfig {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public GeneradorPreguntasDiario generadorPreguntasDiario() {
        return new GeneradorPreguntasDiario();
    }

    @Bean
    public ObtenerPreguntasCierreUseCase obtenerPreguntasCierreUseCase(GeneradorPreguntasDiario generadorPreguntasDiario) {
        return new ObtenerPreguntasCierreUseCase(generadorPreguntasDiario);
    }

    // Idea Use Cases
    @Bean
    public CapturarIdeaUseCase capturarIdeaUseCase(IdeaRepository ideaRepository) {
        return new CapturarIdeaUseCase(ideaRepository);
    }

    @Bean
    public ListarIdeasPendientesUseCase listarIdeasPendientesUseCase(IdeaRepository ideaRepository) {
        return new ListarIdeasPendientesUseCase(ideaRepository);
    }

    @Bean
    public ProcesarIdeaUseCase procesarIdeaUseCase(IdeaRepository ideaRepository) {
        return new ProcesarIdeaUseCase(ideaRepository);
    }

    @Bean
    public ConvertirIdeaUseCase convertirIdeaUseCase(
            IdeaRepository ideaRepository,
            RecordatorioRepository recordatorioRepository,
            TareaEnfoqueRepository tareaEnfoqueRepository,
            RutinaDiariaRepository rutinaDiariaRepository) {
        return new ConvertirIdeaUseCase(ideaRepository, recordatorioRepository, tareaEnfoqueRepository, rutinaDiariaRepository);
    }

    @Bean
    public EliminarIdeaUseCase eliminarIdeaUseCase(IdeaRepository ideaRepository) {
        return new EliminarIdeaUseCase(ideaRepository);
    }

    // Practicante Use Cases
    @Bean
    public ObtenerPerfilUseCase obtenerPerfilUseCase(PracticanteRepository practicanteRepository) {
        return new ObtenerPerfilUseCase(practicanteRepository);
    }

    @Bean
    public ActualizarPerfilUseCase actualizarPerfilUseCase(PracticanteRepository practicanteRepository) {
        return new ActualizarPerfilUseCase(practicanteRepository);
    }

    // Recordatorio Use Cases
    @Bean
    public CrearRecordatorioUseCase crearRecordatorioUseCase(RecordatorioRepository repo) {
        return new CrearRecordatorioUseCase(repo);
    }

    @Bean
    public CompletarRecordatorioUseCase completarRecordatorioUseCase(RecordatorioRepository repo) {
        return new CompletarRecordatorioUseCase(repo);
    }

    @Bean
    public GestionarRecordatorioUseCase gestionarRecordatorioUseCase(RecordatorioRepository repo) {
        return new GestionarRecordatorioUseCase(repo);
    }

    // TareaEnfoque Use Cases
    @Bean
    public CrearTareaEnfoqueUseCase crearTareaEnfoqueUseCase(TareaEnfoqueRepository repo) {
        return new CrearTareaEnfoqueUseCase(repo);
    }

    @Bean
    public IniciarCicloUseCase iniciarCicloUseCase(TareaEnfoqueRepository repo, Clock clock) {
        return new IniciarCicloUseCase(repo, clock);
    }

    @Bean
    public CompletarCicloActualUseCase completarCicloActualUseCase(TareaEnfoqueRepository repo, Clock clock) {
        return new CompletarCicloActualUseCase(repo, clock);
    }

    @Bean
    public InterrumpirCicloActualUseCase interrumpirCicloActualUseCase(TareaEnfoqueRepository repo, Clock clock) {
        return new InterrumpirCicloActualUseCase(repo, clock);
    }

    @Bean
    public CompletarTareaEnfoqueUseCase completarTareaEnfoqueUseCase(TareaEnfoqueRepository repo) {
        return new CompletarTareaEnfoqueUseCase(repo);
    }

    @Bean
    public GestionarTareaEnfoqueUseCase gestionarTareaEnfoqueUseCase(TareaEnfoqueRepository repo, Clock clock) {
        return new GestionarTareaEnfoqueUseCase(repo, clock);
    }

    // RutinaDiaria Use Cases
    @Bean
    public CrearRutinaDiariaUseCase crearRutinaDiariaUseCase(RutinaDiariaRepository repo) {
        return new CrearRutinaDiariaUseCase(repo);
    }

    @Bean
    public MarcarSerieCompletadaUseCase marcarSerieCompletadaUseCase(
            RutinaDiariaRepository repo,
            CalendarioSiembraRepository calendarioRepo,
            PracticanteRepository practicanteRepo,
            Clock clock) {
        return new MarcarSerieCompletadaUseCase(repo, calendarioRepo, practicanteRepo, clock);
    }

    @Bean
    public GestionarRutinaDiariaUseCase gestionarRutinaDiariaUseCase(RutinaDiariaRepository repo) {
        return new GestionarRutinaDiariaUseCase(repo);
    }

    // Planificacion Use Cases
    @Bean
    public PlanificarRecordatorioUseCase planificarRecordatorioUseCase(
            RecordatorioRepository recordatorioRepo,
            CalendarioSiembraRepository calendarioRepo) {
        return new PlanificarRecordatorioUseCase(recordatorioRepo, calendarioRepo);
    }

    @Bean
    public PlanificarTareaEnfoqueUseCase planificarTareaEnfoqueUseCase(
            TareaEnfoqueRepository enfoqueRepo,
            CalendarioSiembraRepository calendarioRepo) {
        return new PlanificarTareaEnfoqueUseCase(enfoqueRepo, calendarioRepo);
    }

    @Bean
    public PlanificarRutinaDiariaUseCase planificarRutinaDiariaUseCase(
            RutinaDiariaRepository rutinaRepo,
            CalendarioSiembraRepository calendarioRepo) {
        return new PlanificarRutinaDiariaUseCase(rutinaRepo, calendarioRepo);
    }

    @Bean
    public ObtenerAgendaDiaUseCase obtenerAgendaDiaUseCase(CalendarioSiembraRepository calendarioRepo) {
        return new ObtenerAgendaDiaUseCase(calendarioRepo);
    }

    @Bean
    public DesplanificarItemUseCase desplanificarItemUseCase(CalendarioSiembraRepository calendarioRepo) {
        return new DesplanificarItemUseCase(calendarioRepo);
    }

    @Bean
    public ObtenerHistorialAgendaUseCase obtenerHistorialAgendaUseCase(CalendarioSiembraRepository calendarioRepo) {
        return new ObtenerHistorialAgendaUseCase(calendarioRepo);
    }

    @Bean
    public CerrarDiaUseCase cerrarDiaUseCase(
            CalendarioSiembraRepository calendarioRepo,
            PracticanteRepository practicanteRepo,
            Clock clock) {
        return new CerrarDiaUseCase(calendarioRepo, practicanteRepo, clock);
    }

    @Bean
    public CerrarDiasGlobalUseCase cerrarDiasGlobalUseCase(
            CalendarioSiembraRepository calendarioRepo,
            PracticanteRepository practicanteRepo,
            Clock clock) {
        return new CerrarDiasGlobalUseCase(calendarioRepo, practicanteRepo, clock);
    }
}

package com.emersondev.agendahunter.infrastructure.web.planificacion;

import com.emersondev.agendahunter.application.usecase.planificacion.CerrarDiaUseCase;
import com.emersondev.agendahunter.application.usecase.planificacion.ObtenerPreguntasCierreUseCase;
import com.emersondev.agendahunter.application.usecase.planificacion.PlanificarRecordatorioUseCase;
import com.emersondev.agendahunter.application.usecase.planificacion.PlanificarRutinaDiariaUseCase;
import com.emersondev.agendahunter.application.usecase.planificacion.PlanificarTareaEnfoqueUseCase;
import com.emersondev.agendahunter.domain.model.CalendarioSiembra;
import com.emersondev.agendahunter.domain.model.EstadoCiclo;
import com.emersondev.agendahunter.domain.model.Reflexion;
import com.emersondev.agendahunter.domain.model.TipoCiclo;
import com.emersondev.agendahunter.domain.repository.CalendarioSiembraRepository;
import com.emersondev.agendahunter.infrastructure.config.security.PracticanteUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/planificacion")
@RequiredArgsConstructor
public class PlanificacionController {
    private final PlanificarRecordatorioUseCase planificarRecordatorioUseCase;
    private final PlanificarTareaEnfoqueUseCase planificarTareaEnfoqueUseCase;
    private final PlanificarRutinaDiariaUseCase planificarRutinaDiariaUseCase;
    private final CerrarDiaUseCase cerrarDiaUseCase;
    private final ObtenerPreguntasCierreUseCase obtenerPreguntasCierreUseCase;
    private final CalendarioSiembraRepository calendarioSiembraRepository;

    @GetMapping("/preguntas-cierre")
    public ResponseEntity<List<String>> obtenerPreguntasCierre() {
        return ResponseEntity.ok(obtenerPreguntasCierreUseCase.ejecutar());
    }

    @Transactional
    @PostMapping("/recordatorio")
    public ResponseEntity<Void> planificarRecordatorio(
            @Valid @RequestBody PlanificarRequest req,
            @AuthenticationPrincipal PracticanteUserDetails userDetails
    ) {
        planificarRecordatorioUseCase.ejecutar(
                userDetails.getPracticante().getId(),
                req.getItemId(),
                req.getFecha(),
                req.getFaseDia(),
                req.getHoraProgramada()
        );
        return ResponseEntity.ok().build();
    }

    @Transactional
    @PostMapping("/enfoque")
    public ResponseEntity<Void> planificarEnfoque(
            @Valid @RequestBody PlanificarRequest req,
            @AuthenticationPrincipal PracticanteUserDetails userDetails
    ) {
        planificarTareaEnfoqueUseCase.ejecutar(
                userDetails.getPracticante().getId(),
                req.getItemId(),
                req.getFecha(),
                req.getFaseDia(),
                req.getHoraProgramada()
        );
        return ResponseEntity.ok().build();
    }

    @Transactional
    @PostMapping("/rutina")
    public ResponseEntity<Void> planificarRutina(
            @Valid @RequestBody PlanificarRequest req,
            @AuthenticationPrincipal PracticanteUserDetails userDetails
    ) {
        planificarRutinaDiariaUseCase.ejecutar(
                userDetails.getPracticante().getId(),
                req.getItemId(),
                req.getFecha(),
                req.getFaseDia(),
                req.getHoraProgramada()
        );
        return ResponseEntity.ok().build();
    }

    @Transactional
    @PostMapping("/cerrar-dia")
    public ResponseEntity<Void> cerrarDia(
            @Valid @RequestBody CerrarDiaRequest req,
            @AuthenticationPrincipal PracticanteUserDetails userDetails
    ) {
        List<Reflexion> reflexiones = req.getReflexiones() != null
                ? req.getReflexiones().stream()
                .map(dto -> new Reflexion(dto.getPregunta(), dto.getRespuesta()))
                .toList()
                : new ArrayList<>();

        cerrarDiaUseCase.ejecutar(userDetails.getPracticante().getId(), req.getFecha(), reflexiones);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/agenda/{fecha}")
    public ResponseEntity<AgendaDTO> obtenerAgenda(
            @PathVariable LocalDate fecha,
            @AuthenticationPrincipal PracticanteUserDetails userDetails
    ) {
        UUID practicanteId = userDetails.getPracticante().getId();
        CalendarioSiembra planificacion = calendarioSiembraRepository
                .buscarPorPracticanteIdYFecha(practicanteId, fecha)
                .orElse(null);

        if (planificacion == null) {
            return ResponseEntity.notFound().build();
        }

        AgendaDTO dto = new AgendaDTO();
        dto.setPracticanteId(practicanteId);
        dto.setFecha(fecha);
        dto.setItems(new ArrayList<>());

        planificacion.getRecordatorios().forEach(r -> {
            AgendaItemDTO item = new AgendaItemDTO();
            item.setId(r.getId());
            item.setTitulo(r.getTitulo());
            item.setTipo("RECORDATORIO");
            item.setCompletado(r.isCompletado());
            item.setFaseDia(r.getFaseDia());
            item.setHoraProgramada(r.getHoraProgramada());
            dto.getItems().add(item);
        });

        planificacion.getTareasEnfoque().forEach(t -> {
            AgendaItemDTO item = new AgendaItemDTO();
            item.setId(t.getId());
            item.setTitulo(t.getTitulo());
            item.setTipo("ENFOQUE");
            item.setCompletado(t.isCompletado());
            item.setFaseDia(t.getFaseDia());
            item.setHoraProgramada(t.getHoraProgramada());
            item.setPomodorosEstimados(t.getPomodorosEstimados());

            long reales = t.getCiclos().stream()
                    .filter(c -> c.getTipo() == TipoCiclo.ENFOQUE && c.getEstado() == EstadoCiclo.COMPLETADO)
                    .count();
            item.setPomodorosReales((int) reales);

            dto.getItems().add(item);
        });

        planificacion.getRutinasDiarias().forEach(r -> {
            AgendaItemDTO item = new AgendaItemDTO();
            item.setId(r.getId());
            item.setTitulo(r.getTitulo());
            item.setTipo("RUTINA");
            item.setCompletado(r.getSeriesCompletadas() >= r.getSeriesTotales());
            item.setFaseDia(r.getFaseDia());
            item.setHoraProgramada(r.getHoraProgramada());
            dto.getItems().add(item);
        });

        return ResponseEntity.ok(dto);
    }
}

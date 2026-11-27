package com.emersondev.agendahunter.infrastructure.web.planificacion;

import com.emersondev.agendahunter.application.usecase.planificacion.CerrarDiaUseCase;
import com.emersondev.agendahunter.application.usecase.planificacion.DesplanificarItemUseCase;
import com.emersondev.agendahunter.application.usecase.planificacion.ObtenerAgendaDiaUseCase;
import com.emersondev.agendahunter.application.usecase.planificacion.ObtenerHistorialAgendaUseCase;
import com.emersondev.agendahunter.application.usecase.planificacion.ObtenerPreguntasCierreUseCase;
import com.emersondev.agendahunter.application.usecase.planificacion.PlanificarRecordatorioUseCase;
import com.emersondev.agendahunter.application.usecase.planificacion.PlanificarRutinaDiariaUseCase;
import com.emersondev.agendahunter.application.usecase.planificacion.PlanificarTareaEnfoqueUseCase;
import com.emersondev.agendahunter.domain.model.Reflexion;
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
    private final ObtenerAgendaDiaUseCase obtenerAgendaDiaUseCase;
    private final DesplanificarItemUseCase desplanificarItemUseCase;
    private final ObtenerHistorialAgendaUseCase obtenerHistorialAgendaUseCase;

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
    @DeleteMapping("/agenda/{fecha}/items/{tipo}/{itemId}")
    public ResponseEntity<Void> desplanificarItem(
            @PathVariable LocalDate fecha,
            @PathVariable String tipo,
            @PathVariable UUID itemId,
            @AuthenticationPrincipal PracticanteUserDetails userDetails
    ) {
        desplanificarItemUseCase.ejecutar(userDetails.getPracticante().getId(), fecha, tipo, itemId);
        return ResponseEntity.noContent().build();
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
        return obtenerAgendaDiaUseCase.ejecutar(userDetails.getPracticante().getId(), fecha)
                .map(AgendaDTO::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/historial")
    public ResponseEntity<List<AgendaDTO>> obtenerHistorial(
            @RequestParam LocalDate desde,
            @RequestParam LocalDate hasta,
            @AuthenticationPrincipal PracticanteUserDetails userDetails
    ) {
        List<AgendaDTO> historial = obtenerHistorialAgendaUseCase
                .ejecutar(userDetails.getPracticante().getId(), desde, hasta)
                .stream()
                .map(AgendaDTO::from)
                .toList();
        return ResponseEntity.ok(historial);
    }
}

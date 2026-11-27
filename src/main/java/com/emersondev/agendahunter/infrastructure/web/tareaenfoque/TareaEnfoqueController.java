package com.emersondev.agendahunter.infrastructure.web.tareaenfoque;

import com.emersondev.agendahunter.application.usecase.tareaenfoque.CompletarCicloActualUseCase;
import com.emersondev.agendahunter.application.usecase.tareaenfoque.CrearTareaEnfoqueUseCase;
import com.emersondev.agendahunter.application.usecase.tareaenfoque.IniciarCicloUseCase;
import com.emersondev.agendahunter.domain.exception.DomainException;
import com.emersondev.agendahunter.domain.model.TipoCiclo;
import com.emersondev.agendahunter.infrastructure.config.security.PracticanteUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tareas-enfoque")
@RequiredArgsConstructor
public class TareaEnfoqueController {
    private final CrearTareaEnfoqueUseCase crearUseCase;
    private final IniciarCicloUseCase iniciarUseCase;
    private final CompletarCicloActualUseCase completarUseCase;

    @PostMapping
    public ResponseEntity<?> crear(
            @Valid @RequestBody CrearTareaEnfoqueRequest req,
            @AuthenticationPrincipal PracticanteUserDetails userDetails
    ) {
        UUID practicanteId = userDetails.getPracticante().getId();
        int estimacion = req.getPomodorosEstimados() != null ? req.getPomodorosEstimados() : 1;
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(crearUseCase.ejecutar(practicanteId, req.getTitulo().trim(), estimacion));
    }

    @PostMapping("/{id}/iniciar-ciclo")
    public ResponseEntity<Void> iniciarCiclo(
            @PathVariable UUID id,
            @Valid @RequestBody(required = false) IniciarCicloRequest req,
            @AuthenticationPrincipal PracticanteUserDetails userDetails
    ) {
        int duracion = (req != null && req.getDuracionMinutos() != null) ? req.getDuracionMinutos() : 25;
        TipoCiclo tipoEnum = TipoCiclo.ENFOQUE;
        if (req != null && req.getTipo() != null && !req.getTipo().isBlank()) {
            try {
                tipoEnum = TipoCiclo.valueOf(req.getTipo().trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ex) {
                throw new DomainException("Tipo de ciclo inválido. Valores permitidos: ENFOQUE, RECESO");
            }
        }

        iniciarUseCase.ejecutar(userDetails.getPracticante().getId(), id, duracion, tipoEnum);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/completar-ciclo")
    public ResponseEntity<Void> completarCiclo(
            @PathVariable UUID id,
            @AuthenticationPrincipal PracticanteUserDetails userDetails
    ) {
        completarUseCase.ejecutar(userDetails.getPracticante().getId(), id);
        return ResponseEntity.ok().build();
    }
}

package com.emersondev.agendahunter.infrastructure.web.rutinadiaria;

import com.emersondev.agendahunter.application.usecase.rutinadiaria.CrearRutinaDiariaUseCase;
import com.emersondev.agendahunter.application.usecase.rutinadiaria.MarcarSerieCompletadaUseCase;
import com.emersondev.agendahunter.infrastructure.config.security.PracticanteUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/rutinas")
@RequiredArgsConstructor
public class RutinaDiariaController {
    private final CrearRutinaDiariaUseCase crearUseCase;
    private final MarcarSerieCompletadaUseCase marcarUseCase;

    @PostMapping
    public ResponseEntity<?> crear(
            @Valid @RequestBody CrearRutinaDiariaRequest req,
            @AuthenticationPrincipal PracticanteUserDetails userDetails
    ) {
        UUID practicanteId = userDetails.getPracticante().getId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(crearUseCase.ejecutar(practicanteId, req.getTitulo().trim(), req.getSeriesTotales()));
    }

    @PostMapping("/{id}/marcar-serie")
    public ResponseEntity<Void> marcarSerie(
            @PathVariable UUID id,
            @AuthenticationPrincipal PracticanteUserDetails userDetails
    ) {
        marcarUseCase.ejecutar(userDetails.getPracticante().getId(), id);
        return ResponseEntity.ok().build();
    }
}

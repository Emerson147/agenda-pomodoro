package com.emersondev.agendahunter.infrastructure.web.rutinadiaria;

import com.emersondev.agendahunter.application.usecase.rutinadiaria.CrearRutinaDiariaUseCase;
import com.emersondev.agendahunter.application.usecase.rutinadiaria.GestionarRutinaDiariaUseCase;
import com.emersondev.agendahunter.application.usecase.rutinadiaria.MarcarSerieCompletadaUseCase;
import com.emersondev.agendahunter.infrastructure.config.security.PracticanteUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/rutinas")
@RequiredArgsConstructor
public class RutinaDiariaController {
    private final CrearRutinaDiariaUseCase crearUseCase;
    private final MarcarSerieCompletadaUseCase marcarUseCase;
    private final GestionarRutinaDiariaUseCase gestionarUseCase;

    @GetMapping
    public ResponseEntity<List<RutinaDiariaDTO>> listar(
            @AuthenticationPrincipal PracticanteUserDetails userDetails
    ) {
        List<RutinaDiariaDTO> lista = gestionarUseCase.listar(userDetails.getPracticante().getId())
                .stream()
                .map(RutinaDiariaDTO::from)
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PostMapping
    public ResponseEntity<RutinaDiariaDTO> crear(
            @Valid @RequestBody CrearRutinaDiariaRequest req,
            @AuthenticationPrincipal PracticanteUserDetails userDetails
    ) {
        UUID practicanteId = userDetails.getPracticante().getId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(RutinaDiariaDTO.from(crearUseCase.ejecutar(practicanteId, req.getTitulo().trim(), req.getSeriesTotales())));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RutinaDiariaDTO> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody CrearRutinaDiariaRequest req,
            @AuthenticationPrincipal PracticanteUserDetails userDetails
    ) {
        return ResponseEntity.ok(RutinaDiariaDTO.from(
                gestionarUseCase.actualizar(userDetails.getPracticante().getId(), id, req.getTitulo(), req.getSeriesTotales())
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable UUID id,
            @AuthenticationPrincipal PracticanteUserDetails userDetails
    ) {
        gestionarUseCase.eliminar(userDetails.getPracticante().getId(), id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/marcar-serie")
    public ResponseEntity<Void> marcarSerie(
            @PathVariable UUID id,
            @RequestParam(required = false) LocalDate fecha,
            @AuthenticationPrincipal PracticanteUserDetails userDetails
    ) {
        marcarUseCase.ejecutar(userDetails.getPracticante().getId(), id, fecha);
        return ResponseEntity.ok().build();
    }
}

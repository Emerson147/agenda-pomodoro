package com.emersondev.agendahunter.infrastructure.web.recordatorio;

import com.emersondev.agendahunter.application.usecase.recordatorio.CompletarRecordatorioUseCase;
import com.emersondev.agendahunter.application.usecase.recordatorio.CrearRecordatorioUseCase;
import com.emersondev.agendahunter.infrastructure.config.security.PracticanteUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/recordatorios")
@RequiredArgsConstructor
public class RecordatorioController {
    private final CrearRecordatorioUseCase crearUseCase;
    private final CompletarRecordatorioUseCase completarUseCase;

    @PostMapping
    public ResponseEntity<?> crear(
            @Valid @RequestBody CrearRecordatorioRequest req,
            @AuthenticationPrincipal PracticanteUserDetails userDetails
    ) {
        UUID practicanteId = userDetails.getPracticante().getId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(crearUseCase.ejecutar(practicanteId, req.getTitulo().trim()));
    }

    @PostMapping("/{id}/completar")
    public ResponseEntity<Void> completar(
            @PathVariable UUID id,
            @AuthenticationPrincipal PracticanteUserDetails userDetails
    ) {
        completarUseCase.ejecutar(userDetails.getPracticante().getId(), id);
        return ResponseEntity.ok().build();
    }
}

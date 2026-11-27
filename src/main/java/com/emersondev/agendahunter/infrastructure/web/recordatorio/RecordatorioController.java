package com.emersondev.agendahunter.infrastructure.web.recordatorio;

import com.emersondev.agendahunter.application.usecase.recordatorio.CompletarRecordatorioUseCase;
import com.emersondev.agendahunter.application.usecase.recordatorio.CrearRecordatorioUseCase;
import com.emersondev.agendahunter.application.usecase.recordatorio.GestionarRecordatorioUseCase;
import com.emersondev.agendahunter.infrastructure.config.security.PracticanteUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/recordatorios")
@RequiredArgsConstructor
public class RecordatorioController {
    private final CrearRecordatorioUseCase crearUseCase;
    private final CompletarRecordatorioUseCase completarUseCase;
    private final GestionarRecordatorioUseCase gestionarUseCase;

    @GetMapping
    public ResponseEntity<List<RecordatorioDTO>> listar(
            @AuthenticationPrincipal PracticanteUserDetails userDetails
    ) {
        List<RecordatorioDTO> lista = gestionarUseCase.listar(userDetails.getPracticante().getId())
                .stream()
                .map(RecordatorioDTO::from)
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PostMapping
    public ResponseEntity<RecordatorioDTO> crear(
            @Valid @RequestBody CrearRecordatorioRequest req,
            @AuthenticationPrincipal PracticanteUserDetails userDetails
    ) {
        UUID practicanteId = userDetails.getPracticante().getId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(RecordatorioDTO.from(crearUseCase.ejecutar(practicanteId, req.getTitulo().trim())));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RecordatorioDTO> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody CrearRecordatorioRequest req,
            @AuthenticationPrincipal PracticanteUserDetails userDetails
    ) {
        return ResponseEntity.ok(RecordatorioDTO.from(
                gestionarUseCase.actualizar(userDetails.getPracticante().getId(), id, req.getTitulo())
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

    @PostMapping("/{id}/completar")
    public ResponseEntity<Void> completar(
            @PathVariable UUID id,
            @AuthenticationPrincipal PracticanteUserDetails userDetails
    ) {
        completarUseCase.ejecutar(userDetails.getPracticante().getId(), id);
        return ResponseEntity.ok().build();
    }
}

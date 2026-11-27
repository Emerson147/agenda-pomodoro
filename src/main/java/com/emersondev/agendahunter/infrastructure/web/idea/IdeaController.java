package com.emersondev.agendahunter.infrastructure.web.idea;

import com.emersondev.agendahunter.application.usecase.idea.CapturarIdeaUseCase;
import com.emersondev.agendahunter.application.usecase.idea.ConvertirIdeaUseCase;
import com.emersondev.agendahunter.application.usecase.idea.EliminarIdeaUseCase;
import com.emersondev.agendahunter.application.usecase.idea.ListarIdeasPendientesUseCase;
import com.emersondev.agendahunter.application.usecase.idea.ProcesarIdeaUseCase;
import com.emersondev.agendahunter.domain.model.Idea;
import com.emersondev.agendahunter.infrastructure.config.security.PracticanteUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/ideas")
@RequiredArgsConstructor
public class IdeaController {

    private final CapturarIdeaUseCase capturarIdeaUseCase;
    private final ListarIdeasPendientesUseCase listarIdeasPendientesUseCase;
    private final ProcesarIdeaUseCase procesarIdeaUseCase;
    private final ConvertirIdeaUseCase convertirIdeaUseCase;
    private final EliminarIdeaUseCase eliminarIdeaUseCase;

    @PostMapping
    public ResponseEntity<IdeaDTO> capturarIdea(
            @Valid @RequestBody CapturarIdeaRequest request,
            @AuthenticationPrincipal PracticanteUserDetails userDetails
    ) {
        Idea nuevaIdea = capturarIdeaUseCase.ejecutar(userDetails.getPracticante().getId(), request.getContenido());
        return ResponseEntity.status(HttpStatus.CREATED).body(IdeaDTO.from(nuevaIdea));
    }

    @GetMapping("/pendientes")
    public ResponseEntity<List<IdeaDTO>> listarPendientes(@AuthenticationPrincipal PracticanteUserDetails userDetails) {
        List<IdeaDTO> dtos = listarIdeasPendientesUseCase.ejecutar(userDetails.getPracticante().getId())
                .stream()
                .map(IdeaDTO::from)
                .toList();
        return ResponseEntity.ok(dtos);
    }

    @PutMapping("/{id}/procesar")
    public ResponseEntity<Void> procesarIdea(
            @PathVariable UUID id,
            @AuthenticationPrincipal PracticanteUserDetails userDetails
    ) {
        procesarIdeaUseCase.ejecutar(userDetails.getPracticante().getId(), id);
        return ResponseEntity.noContent().build();
    }

    @Transactional
    @PostMapping("/{id}/convertir")
    public ResponseEntity<ConvertirIdeaUseCase.ResultadoConversion> convertirIdea(
            @PathVariable UUID id,
            @Valid @RequestBody ConvertirIdeaRequest request,
            @AuthenticationPrincipal PracticanteUserDetails userDetails
    ) {
        var resultado = convertirIdeaUseCase.ejecutar(
                userDetails.getPracticante().getId(),
                id,
                request.getTipo(),
                request.getPomodorosEstimados(),
                request.getSeriesTotales()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(resultado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarIdea(
            @PathVariable UUID id,
            @AuthenticationPrincipal PracticanteUserDetails userDetails
    ) {
        eliminarIdeaUseCase.ejecutar(userDetails.getPracticante().getId(), id);
        return ResponseEntity.noContent().build();
    }
}

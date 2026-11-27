package com.emersondev.agendahunter.infrastructure.web.practicante;

import com.emersondev.agendahunter.application.usecase.practicante.ActualizarPerfilUseCase;
import com.emersondev.agendahunter.application.usecase.practicante.ObtenerPerfilUseCase;
import com.emersondev.agendahunter.domain.model.Practicante;
import com.emersondev.agendahunter.infrastructure.config.security.PracticanteUserDetails;
import com.emersondev.agendahunter.infrastructure.web.auth.PracticanteDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/practicantes")
@RequiredArgsConstructor
public class PracticanteController {

    private final ObtenerPerfilUseCase obtenerPerfilUseCase;
    private final ActualizarPerfilUseCase actualizarPerfilUseCase;

    @GetMapping("/me")
    public ResponseEntity<PracticanteDTO> obtenerMiPerfil(@AuthenticationPrincipal PracticanteUserDetails userDetails) {
        UUID practicanteId = userDetails.getPracticante().getId();
        log.info("Obteniendo perfil para practicante: {}", practicanteId);

        Practicante practicante = obtenerPerfilUseCase.ejecutar(practicanteId);
        return ResponseEntity.ok(PracticanteDTO.from(practicante));
    }

    @PatchMapping("/me")
    public ResponseEntity<PracticanteDTO> actualizarMiPerfil(
            @Valid @RequestBody ActualizarPerfilRequest request,
            @AuthenticationPrincipal PracticanteUserDetails userDetails
    ) {
        Practicante actualizado = actualizarPerfilUseCase.ejecutar(
                userDetails.getPracticante().getId(),
                request.getNombre(),
                request.getZonaHoraria()
        );
        return ResponseEntity.ok(PracticanteDTO.from(actualizado));
    }
}

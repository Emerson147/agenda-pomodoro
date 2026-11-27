package com.emersondev.agendahunter.infrastructure.web.tareaenfoque;

import com.emersondev.agendahunter.application.usecase.tareaenfoque.GestionarTareaEnfoqueUseCase;

import java.util.UUID;

public record CicloActivoDTO(
        UUID tareaId,
        String tituloTarea,
        TareaEnfoqueDTO.CicloEnfoqueDTO ciclo,
        long segundosRestantes
) {
    public static CicloActivoDTO from(GestionarTareaEnfoqueUseCase.CicloActivo activo) {
        return new CicloActivoDTO(
                activo.tareaId(),
                activo.tituloTarea(),
                TareaEnfoqueDTO.CicloEnfoqueDTO.from(activo.ciclo()),
                activo.segundosRestantes()
        );
    }
}

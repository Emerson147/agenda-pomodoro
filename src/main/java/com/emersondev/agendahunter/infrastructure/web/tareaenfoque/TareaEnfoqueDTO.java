package com.emersondev.agendahunter.infrastructure.web.tareaenfoque;

import com.emersondev.agendahunter.domain.model.CicloEnfoque;
import com.emersondev.agendahunter.domain.model.EstadoCiclo;
import com.emersondev.agendahunter.domain.model.TareaEnfoque;
import com.emersondev.agendahunter.domain.model.TipoCiclo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record TareaEnfoqueDTO(
        UUID id,
        UUID practicanteId,
        String titulo,
        boolean completado,
        int pomodorosEstimados,
        int pomodorosReales,
        boolean cicloEnCurso,
        List<CicloEnfoqueDTO> ciclos,
        String faseDia,
        String horaProgramada
) {
    public record CicloEnfoqueDTO(
            UUID id,
            LocalDateTime horaInicio,
            LocalDateTime horaFin,
            EstadoCiclo estado,
            int duracionMinutos,
            TipoCiclo tipo
    ) {
        public static CicloEnfoqueDTO from(CicloEnfoque c) {
            return new CicloEnfoqueDTO(
                    c.getId(),
                    c.getHoraInicio(),
                    c.getHoraFin(),
                    c.getEstado(),
                    c.getDuracionMinutos(),
                    c.getTipo()
            );
        }
    }

    public static TareaEnfoqueDTO from(TareaEnfoque t) {
        return new TareaEnfoqueDTO(
                t.getId(),
                t.getPracticanteId(),
                t.getTitulo(),
                t.isCompletado(),
                t.getPomodorosEstimados(),
                t.pomodorosEnfoqueCompletados(),
                t.tieneCicloEnCurso(),
                t.getCiclos().stream().map(CicloEnfoqueDTO::from).toList(),
                t.getFaseDia(),
                t.getHoraProgramada()
        );
    }
}

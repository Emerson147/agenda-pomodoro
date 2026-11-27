package com.emersondev.agendahunter.infrastructure.web.recordatorio;

import com.emersondev.agendahunter.domain.model.Recordatorio;

import java.util.UUID;

public record RecordatorioDTO(
        UUID id,
        UUID practicanteId,
        String titulo,
        boolean completado,
        String faseDia,
        String horaProgramada
) {
    public static RecordatorioDTO from(Recordatorio r) {
        return new RecordatorioDTO(
                r.getId(),
                r.getPracticanteId(),
                r.getTitulo(),
                r.isCompletado(),
                r.getFaseDia(),
                r.getHoraProgramada()
        );
    }
}

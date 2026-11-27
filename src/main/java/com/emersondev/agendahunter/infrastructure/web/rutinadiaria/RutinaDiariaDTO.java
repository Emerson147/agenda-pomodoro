package com.emersondev.agendahunter.infrastructure.web.rutinadiaria;

import com.emersondev.agendahunter.domain.model.RutinaDiaria;

import java.util.UUID;

public record RutinaDiariaDTO(
        UUID id,
        UUID practicanteId,
        String titulo,
        int seriesTotales,
        int seriesCompletadas,
        boolean completada,
        String faseDia,
        String horaProgramada
) {
    public static RutinaDiariaDTO from(RutinaDiaria r) {
        return new RutinaDiariaDTO(
                r.getId(),
                r.getPracticanteId(),
                r.getTitulo(),
                r.getSeriesTotales(),
                r.getSeriesCompletadas(),
                r.estaCompletada(),
                r.getFaseDia(),
                r.getHoraProgramada()
        );
    }
}

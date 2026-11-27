package com.emersondev.agendahunter.infrastructure.web.planificacion;

import lombok.Data;

import java.util.UUID;

@Data
public class AgendaItemDTO {
    private UUID id;
    private String titulo;
    private String tipo;
    private boolean completado;
    private String faseDia;
    private String horaProgramada;
    private Integer pomodorosEstimados;
    private Integer pomodorosReales;
    private Boolean cicloEnCurso;
    private Integer seriesTotales;
    private Integer seriesCompletadas;
}

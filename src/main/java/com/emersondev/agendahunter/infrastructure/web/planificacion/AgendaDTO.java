package com.emersondev.agendahunter.infrastructure.web.planificacion;

import com.emersondev.agendahunter.domain.model.CalendarioSiembra;
import lombok.Data;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
public class AgendaDTO {
    private UUID practicanteId;
    private LocalDate fecha;
    private boolean diaCerrado;
    private List<AgendaItemDTO> items;
    private List<ReflexionDTO> reflexiones;

    public static AgendaDTO from(CalendarioSiembra planificacion) {
        AgendaDTO dto = new AgendaDTO();
        dto.setPracticanteId(planificacion.getPracticanteId());
        dto.setFecha(planificacion.getFecha());
        dto.setDiaCerrado(planificacion.isDiaCerrado());
        dto.setItems(new ArrayList<>());

        planificacion.getRecordatorios().forEach(r -> {
            AgendaItemDTO item = new AgendaItemDTO();
            item.setId(r.getId());
            item.setTitulo(r.getTitulo());
            item.setTipo("RECORDATORIO");
            item.setCompletado(r.isCompletado());
            item.setFaseDia(r.getFaseDia());
            item.setHoraProgramada(r.getHoraProgramada());
            dto.getItems().add(item);
        });

        planificacion.getTareasEnfoque().forEach(t -> {
            AgendaItemDTO item = new AgendaItemDTO();
            item.setId(t.getId());
            item.setTitulo(t.getTitulo());
            item.setTipo("ENFOQUE");
            item.setCompletado(t.isCompletado());
            item.setFaseDia(t.getFaseDia());
            item.setHoraProgramada(t.getHoraProgramada());
            item.setPomodorosEstimados(t.getPomodorosEstimados());
            item.setPomodorosReales(t.pomodorosEnfoqueCompletados());
            item.setCicloEnCurso(t.tieneCicloEnCurso());
            dto.getItems().add(item);
        });

        planificacion.getRutinasDiarias().forEach(r -> {
            AgendaItemDTO item = new AgendaItemDTO();
            item.setId(r.getId());
            item.setTitulo(r.getTitulo());
            item.setTipo("RUTINA");
            item.setCompletado(r.estaCompletada());
            item.setFaseDia(r.getFaseDia());
            item.setHoraProgramada(r.getHoraProgramada());
            item.setSeriesTotales(r.getSeriesTotales());
            item.setSeriesCompletadas(r.getSeriesCompletadas());
            dto.getItems().add(item);
        });

        dto.setReflexiones(planificacion.getReflexiones().stream().map(ref -> {
            ReflexionDTO rDto = new ReflexionDTO();
            rDto.setPregunta(ref.getPregunta());
            rDto.setRespuesta(ref.getRespuesta());
            return rDto;
        }).toList());

        return dto;
    }
}

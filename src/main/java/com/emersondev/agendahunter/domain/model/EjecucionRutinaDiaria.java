package com.emersondev.agendahunter.domain.model;

import com.emersondev.agendahunter.domain.exception.DomainException;
import lombok.Getter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
public class EjecucionRutinaDiaria {
    private final UUID id;
    private final UUID rutinaId;
    private final UUID practicanteId;
    private final LocalDate fecha;
    private int seriesCompletadas;
    private String faseDia;
    private String horaProgramada;

    public EjecucionRutinaDiaria(UUID id, UUID rutinaId, UUID practicanteId, LocalDate fecha,
                                 int seriesCompletadas, String faseDia, String horaProgramada) {
        if (rutinaId == null) throw new DomainException("El rutinaId es obligatorio.");
        if (practicanteId == null) throw new DomainException("El practicanteId es obligatorio.");
        if (fecha == null) throw new DomainException("La fecha es obligatoria.");
        if (seriesCompletadas < 0) throw new DomainException("Las series completadas no pueden ser negativas.");

        this.id = id != null ? id : UUID.randomUUID();
        this.rutinaId = rutinaId;
        this.practicanteId = practicanteId;
        this.fecha = fecha;
        this.seriesCompletadas = seriesCompletadas;
        this.faseDia = faseDia;
        this.horaProgramada = horaProgramada;
    }

    public static EjecucionRutinaDiaria iniciar(UUID rutinaId, UUID practicanteId, LocalDate fecha,
                                                String faseDia, String horaProgramada) {
        return new EjecucionRutinaDiaria(UUID.randomUUID(), rutinaId, practicanteId, fecha, 0, faseDia, horaProgramada);
    }

    public void programar(String faseDia, String horaProgramada) {
        this.faseDia = faseDia;
        this.horaProgramada = horaProgramada;
    }

    public void marcarSerieCompletada(int seriesTotales) {
        if (this.seriesCompletadas >= seriesTotales) {
            throw DomainException.conflict("Ya has completado todas las series de esta rutina para este día.");
        }
        this.seriesCompletadas++;
    }
}

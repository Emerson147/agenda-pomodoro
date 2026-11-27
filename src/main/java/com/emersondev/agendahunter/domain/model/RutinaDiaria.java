package com.emersondev.agendahunter.domain.model;

import com.emersondev.agendahunter.domain.exception.DomainException;
import lombok.Getter;

import java.util.UUID;

@Getter
public class RutinaDiaria {
    private final UUID id;
    private final UUID practicanteId;
    private String titulo;
    private int seriesTotales;
    private int seriesCompletadas;
    private String faseDia;
    private String horaProgramada;

    public RutinaDiaria(UUID id, UUID practicanteId, String titulo, int seriesTotales, int seriesCompletadas, String faseDia, String horaProgramada) {
        if (practicanteId == null) {
            throw new DomainException("El practicanteId es obligatorio.");
        }
        if (titulo == null || titulo.isBlank()) {
            throw new DomainException("El título de la rutina es obligatorio.");
        }
        if (seriesTotales < 1) {
            throw new DomainException("Las series totales deben ser al menos 1.");
        }
        if (seriesCompletadas < 0) {
            throw new DomainException("Las series completadas no pueden ser negativas.");
        }
        this.id = id != null ? id : UUID.randomUUID();
        this.practicanteId = practicanteId;
        this.titulo = titulo.trim();
        this.seriesTotales = seriesTotales;
        this.seriesCompletadas = seriesCompletadas;
        this.faseDia = faseDia;
        this.horaProgramada = horaProgramada;
    }

    public void actualizar(String nuevoTitulo, int nuevasSeriesTotales) {
        if (nuevoTitulo == null || nuevoTitulo.isBlank()) {
            throw new DomainException("El título de la rutina es obligatorio.");
        }
        if (nuevasSeriesTotales < 1) {
            throw new DomainException("Las series totales deben ser al menos 1.");
        }
        this.titulo = nuevoTitulo.trim();
        this.seriesTotales = nuevasSeriesTotales;
    }

    public void setFaseDia(String faseDia) {
        this.faseDia = faseDia;
    }

    public void setHoraProgramada(String horaProgramada) {
        this.horaProgramada = horaProgramada;
    }

    public boolean estaCompletada() {
        return this.seriesCompletadas >= this.seriesTotales;
    }

    public RutinaDiaria conProgresoDiario(int seriesCompletadasDia, String faseDiaDia, String horaProgramadaDia) {
        return new RutinaDiaria(
                this.id,
                this.practicanteId,
                this.titulo,
                this.seriesTotales,
                seriesCompletadasDia,
                faseDiaDia != null ? faseDiaDia : this.faseDia,
                horaProgramadaDia != null ? horaProgramadaDia : this.horaProgramada
        );
    }

    public void marcarSerieCompletada() {
        if (this.seriesCompletadas >= this.seriesTotales) {
            throw DomainException.conflict("Ya has completado todas las series de esta rutina.");
        }
        this.seriesCompletadas++;
    }
}

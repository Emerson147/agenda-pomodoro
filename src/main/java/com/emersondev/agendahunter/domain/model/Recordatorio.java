package com.emersondev.agendahunter.domain.model;

import com.emersondev.agendahunter.domain.exception.DomainException;
import lombok.Getter;

import java.util.UUID;

@Getter
public class Recordatorio {
    private final UUID id;
    private final UUID practicanteId;
    private String titulo;
    private boolean completado;
    private String faseDia;
    private String horaProgramada;

    public Recordatorio(UUID id, UUID practicanteId, String titulo, boolean completado, String faseDia, String horaProgramada) {
        if (practicanteId == null) {
            throw new DomainException("El practicanteId es obligatorio.");
        }
        if (titulo == null || titulo.isBlank()) {
            throw new DomainException("El título del recordatorio es obligatorio.");
        }
        this.id = id != null ? id : UUID.randomUUID();
        this.practicanteId = practicanteId;
        this.titulo = titulo.trim();
        this.completado = completado;
        this.faseDia = faseDia;
        this.horaProgramada = horaProgramada;
    }

    public void actualizarTitulo(String nuevoTitulo) {
        if (nuevoTitulo == null || nuevoTitulo.isBlank()) {
            throw new DomainException("El título del recordatorio es obligatorio.");
        }
        this.titulo = nuevoTitulo.trim();
    }

    public void setFaseDia(String faseDia) {
        this.faseDia = faseDia;
    }

    public void setHoraProgramada(String horaProgramada) {
        this.horaProgramada = horaProgramada;
    }

    public void completar() {
        if (this.completado) {
            throw DomainException.conflict("El recordatorio ya se encuentra completado.");
        }
        this.completado = true;
    }
}

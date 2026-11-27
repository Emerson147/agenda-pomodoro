package com.emersondev.agendahunter.domain.model;

import com.emersondev.agendahunter.domain.exception.DomainException;
import lombok.Getter;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
public class Idea {
    private final UUID id;
    private final UUID practicanteId;
    private final String contenido;
    private final LocalDateTime fechaCaptura;
    private boolean procesada;

    public Idea(UUID practicanteId, String contenido) {
        this(practicanteId, contenido, Clock.systemDefaultZone());
    }

    public Idea(UUID practicanteId, String contenido, Clock clock) {
        if (practicanteId == null) {
            throw new DomainException("El practicanteId es obligatorio.");
        }
        if (contenido == null || contenido.isBlank()) {
            throw new DomainException("El contenido de la idea no puede estar vacío.");
        }

        this.id = UUID.randomUUID();
        this.practicanteId = practicanteId;
        this.contenido = contenido.trim();
        this.fechaCaptura = LocalDateTime.now(clock);
        this.procesada = false;
    }

    public Idea(UUID id, UUID practicanteId, String contenido, LocalDateTime fechaCaptura, boolean procesada) {
        this.id = id != null ? id : UUID.randomUUID();
        this.practicanteId = practicanteId;
        this.contenido = contenido;
        this.fechaCaptura = fechaCaptura;
        this.procesada = procesada;
    }

    public void procesar() {
        if (this.procesada) {
            throw DomainException.conflict("Esta idea ya fue procesada.");
        }
        this.procesada = true;
    }
}

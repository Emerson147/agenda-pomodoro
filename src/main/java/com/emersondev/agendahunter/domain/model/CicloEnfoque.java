package com.emersondev.agendahunter.domain.model;

import com.emersondev.agendahunter.domain.exception.DomainException;
import lombok.Getter;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
public class CicloEnfoque {
    private static final int MIN_DURACION_MINUTOS = 1;
    private static final int MAX_DURACION_MINUTOS = 180;

    private final UUID id;
    private final LocalDateTime horaInicio;
    private LocalDateTime horaFin;
    private EstadoCiclo estado;
    private final int duracionMinutos;
    private final TipoCiclo tipo;

    public CicloEnfoque(int duracionMinutos, TipoCiclo tipo) {
        this(duracionMinutos, tipo, Clock.systemDefaultZone());
    }

    public CicloEnfoque(int duracionMinutos, TipoCiclo tipo, Clock clock) {
        if (duracionMinutos < MIN_DURACION_MINUTOS || duracionMinutos > MAX_DURACION_MINUTOS) {
            throw new DomainException("La duración del ciclo debe estar entre 1 y 180 minutos.");
        }
        this.id = UUID.randomUUID();
        this.horaInicio = LocalDateTime.now(clock);
        this.estado = EstadoCiclo.EN_CURSO;
        this.duracionMinutos = duracionMinutos;
        this.tipo = tipo != null ? tipo : TipoCiclo.ENFOQUE;
    }

    public CicloEnfoque(UUID id, LocalDateTime horaInicio, LocalDateTime horaFin, EstadoCiclo estado, int duracionMinutos, TipoCiclo tipo) {
        this.id = id != null ? id : UUID.randomUUID();
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.estado = estado;
        this.duracionMinutos = duracionMinutos;
        this.tipo = tipo != null ? tipo : TipoCiclo.ENFOQUE;
    }

    public boolean estaEnCurso() {
        return this.estado == EstadoCiclo.EN_CURSO;
    }

    public void completar(Clock clock) {
        if (!estaEnCurso()) {
            throw DomainException.conflict("El ciclo actual no está en curso.");
        }
        LocalDateTime ahora = LocalDateTime.now(clock);
        if (ahora.isBefore(this.horaInicio.plusMinutes(this.duracionMinutos))) {
            throw new DomainException("Deben pasar al menos " + this.duracionMinutos + " minutos desde el inicio del ciclo.");
        }
        this.estado = EstadoCiclo.COMPLETADO;
        this.horaFin = ahora;
    }

    public void interrumpir(Clock clock) {
        if (!estaEnCurso()) {
            throw DomainException.conflict("El ciclo actual no está en curso.");
        }
        this.estado = EstadoCiclo.INTERRUMPIDO;
        this.horaFin = LocalDateTime.now(clock);
    }
}

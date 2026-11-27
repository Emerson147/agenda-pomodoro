package com.emersondev.agendahunter.domain.model;

import com.emersondev.agendahunter.domain.exception.DomainException;
import lombok.Getter;

import java.time.Clock;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Getter
public class TareaEnfoque {
    private final UUID id;
    private final UUID practicanteId;
    private String titulo;
    private boolean completado;
    private int pomodorosEstimados;
    private final List<CicloEnfoque> ciclos;
    private String faseDia;
    private String horaProgramada;

    public TareaEnfoque(UUID id, UUID practicanteId, String titulo, boolean completado, int pomodorosEstimados, List<CicloEnfoque> ciclos, String faseDia, String horaProgramada) {
        if (practicanteId == null) {
            throw new DomainException("El practicanteId es obligatorio.");
        }
        if (titulo == null || titulo.isBlank()) {
            throw new DomainException("El título de la tarea de enfoque es obligatorio.");
        }
        if (pomodorosEstimados < 1) {
            throw new DomainException("Los pomodoros estimados deben ser al menos 1.");
        }
        this.id = id != null ? id : UUID.randomUUID();
        this.practicanteId = practicanteId;
        this.titulo = titulo.trim();
        this.completado = completado;
        this.pomodorosEstimados = pomodorosEstimados;
        this.ciclos = ciclos != null ? new ArrayList<>(ciclos) : new ArrayList<>();
        this.faseDia = faseDia;
        this.horaProgramada = horaProgramada;
    }

    public void actualizar(String nuevoTitulo, int nuevosPomodorosEstimados) {
        if (nuevoTitulo == null || nuevoTitulo.isBlank()) {
            throw new DomainException("El título de la tarea de enfoque es obligatorio.");
        }
        if (nuevosPomodorosEstimados < 1) {
            throw new DomainException("Los pomodoros estimados deben ser al menos 1.");
        }
        this.titulo = nuevoTitulo.trim();
        this.pomodorosEstimados = nuevosPomodorosEstimados;
    }

    public Optional<CicloEnfoque> obtenerCicloActivo() {
        return this.ciclos.stream().filter(CicloEnfoque::estaEnCurso).findFirst();
    }

    public List<CicloEnfoque> getCiclos() {
        return Collections.unmodifiableList(this.ciclos);
    }

    public void setFaseDia(String faseDia) {
        this.faseDia = faseDia;
    }

    public void setHoraProgramada(String horaProgramada) {
        this.horaProgramada = horaProgramada;
    }

    public boolean tieneCicloEnCurso() {
        return this.ciclos.stream().anyMatch(CicloEnfoque::estaEnCurso);
    }

    public int pomodorosEnfoqueCompletados() {
        return (int) this.ciclos.stream()
                .filter(c -> c.getTipo() == TipoCiclo.ENFOQUE && c.getEstado() == EstadoCiclo.COMPLETADO)
                .count();
    }

    public void iniciarCiclo(int duracionMinutos, TipoCiclo tipo) {
        iniciarCiclo(duracionMinutos, tipo, Clock.systemDefaultZone());
    }

    public void iniciarCiclo(int duracionMinutos, TipoCiclo tipo, Clock clock) {
        if (this.completado) {
            throw DomainException.conflict("No puedes iniciar un ciclo en una tarea ya completada.");
        }
        if (tieneCicloEnCurso()) {
            throw DomainException.conflict("Ya existe un ciclo en curso en esta tarea.");
        }
        this.ciclos.add(new CicloEnfoque(duracionMinutos, tipo, clock));
    }

    public void completarCicloActual() {
        completarCicloActual(Clock.systemDefaultZone());
    }

    public void completarCicloActual(Clock clock) {
        CicloEnfoque cicloActivo = obtenerCicloEnCurso();
        cicloActivo.completar(clock);
    }

    public void interrumpirCicloActual() {
        interrumpirCicloActual(Clock.systemDefaultZone());
    }

    public void interrumpirCicloActual(Clock clock) {
        CicloEnfoque cicloActivo = obtenerCicloEnCurso();
        cicloActivo.interrumpir(clock);
    }

    public void completar() {
        if (this.completado) {
            throw DomainException.conflict("La tarea de enfoque ya se encuentra completada.");
        }
        if (tieneCicloEnCurso()) {
            throw DomainException.conflict("Debes completar o interrumpir el ciclo en curso antes de completar la tarea.");
        }
        this.completado = true;
    }

    private CicloEnfoque obtenerCicloEnCurso() {
        if (this.ciclos.isEmpty()) {
            throw new DomainException("No hay ciclos iniciados.");
        }
        return this.ciclos.stream()
                .filter(CicloEnfoque::estaEnCurso)
                .findFirst()
                .orElseThrow(() -> DomainException.conflict("El ciclo actual no está en curso."));
    }
}

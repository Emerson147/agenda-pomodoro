package com.emersondev.agendahunter.domain.model;

import com.emersondev.agendahunter.domain.exception.DomainException;
import lombok.Getter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Getter
public class CalendarioSiembra {
    private final UUID id;
    private final UUID practicanteId;
    private final LocalDate fecha;
    private final List<Recordatorio> recordatorios;
    private final List<TareaEnfoque> tareasEnfoque;
    private final List<RutinaDiaria> rutinasDiarias;
    private final List<Reflexion> reflexiones;
    private boolean diaCerrado;

    public List<Recordatorio> getRecordatorios() {
        return Collections.unmodifiableList(this.recordatorios);
    }

    public List<TareaEnfoque> getTareasEnfoque() {
        return Collections.unmodifiableList(this.tareasEnfoque);
    }

    public List<RutinaDiaria> getRutinasDiarias() {
        return Collections.unmodifiableList(this.rutinasDiarias);
    }

    public List<Reflexion> getReflexiones() {
        return Collections.unmodifiableList(this.reflexiones);
    }

    public CalendarioSiembra(UUID practicanteId, LocalDate fecha) {
        if (practicanteId == null) throw new IllegalArgumentException("El practicanteId es obligatorio");
        if (fecha == null) throw new IllegalArgumentException("La fecha es obligatoria");

        this.id = UUID.randomUUID();
        this.practicanteId = practicanteId;
        this.fecha = fecha;
        this.recordatorios = new ArrayList<>();
        this.tareasEnfoque = new ArrayList<>();
        this.rutinasDiarias = new ArrayList<>();
        this.reflexiones = new ArrayList<>();
        this.diaCerrado = false;
    }

    public CalendarioSiembra(UUID id, UUID practicanteId, LocalDate fecha,
                             List<Recordatorio> recordatorios,
                             List<TareaEnfoque> tareasEnfoque,
                             List<RutinaDiaria> rutinasDiarias,
                             List<Reflexion> reflexiones,
                             boolean diaCerrado) {
        this.id = id;
        this.practicanteId = practicanteId;
        this.fecha = fecha;
        this.recordatorios = recordatorios != null ? new ArrayList<>(recordatorios) : new ArrayList<>();
        this.tareasEnfoque = tareasEnfoque != null ? new ArrayList<>(tareasEnfoque) : new ArrayList<>();
        this.rutinasDiarias = rutinasDiarias != null ? new ArrayList<>(rutinasDiarias) : new ArrayList<>();
        this.reflexiones = reflexiones != null ? new ArrayList<>(reflexiones) : new ArrayList<>();
        this.diaCerrado = diaCerrado;
    }

    public static CalendarioSiembra crear(UUID practicanteId, LocalDate fecha) {
        return new CalendarioSiembra(practicanteId, fecha);
    }

    public void agregarRecordatorio(Recordatorio recordatorio) {
        validarDiaAbierto();
        if (recordatorio == null || !this.practicanteId.equals(recordatorio.getPracticanteId())) {
            throw DomainException.forbidden("El recordatorio no pertenece a este practicante.");
        }
        if (this.recordatorios.stream().anyMatch(r -> r.getId().equals(recordatorio.getId()))) {
            throw DomainException.conflict("El recordatorio ya está planificado en este día.");
        }
        if (this.recordatorios.size() + this.tareasEnfoque.size() >= 5) {
            throw new DomainException("Regla Anti-Burnout: Límite de 5 tareas diarias alcanzado. Protege tu ancho de banda mental.");
        }
        this.recordatorios.add(recordatorio);
    }

    public void agregarTareaEnfoque(TareaEnfoque tarea) {
        validarDiaAbierto();
        if (tarea == null || !this.practicanteId.equals(tarea.getPracticanteId())) {
            throw DomainException.forbidden("La tarea de enfoque no pertenece a este practicante.");
        }
        if (this.tareasEnfoque.stream().anyMatch(t -> t.getId().equals(tarea.getId()))) {
            throw DomainException.conflict("La tarea de enfoque ya está planificada en este día.");
        }
        if (this.recordatorios.size() + this.tareasEnfoque.size() >= 5) {
            throw new DomainException("Regla Anti-Burnout: Límite de 5 tareas diarias alcanzado. Protege tu ancho de banda mental.");
        }
        if (this.tareasEnfoque.size() >= 2) {
            throw new DomainException("Regla Anti-Burnout: Solo puedes tener 2 tareas de enfoque por día. Tareas titánicas en exceso causan burnout.");
        }
        this.tareasEnfoque.add(tarea);
    }

    public void agregarRutinaDiaria(RutinaDiaria rutina) {
        validarDiaAbierto();
        if (rutina == null || !this.practicanteId.equals(rutina.getPracticanteId())) {
            throw DomainException.forbidden("La rutina no pertenece a este practicante.");
        }
        if (this.rutinasDiarias.stream().anyMatch(r -> r.getId().equals(rutina.getId()))) {
            throw DomainException.conflict("La rutina ya está planificada en este día.");
        }
        this.rutinasDiarias.add(rutina);
    }

    public void quitarRecordatorio(UUID recordatorioId) {
        validarDiaAbierto();
        if (!this.recordatorios.removeIf(r -> r.getId().equals(recordatorioId))) {
            throw DomainException.notFound("El recordatorio no está planificado en este día.");
        }
    }

    public void quitarTareaEnfoque(UUID tareaId) {
        validarDiaAbierto();
        if (!this.tareasEnfoque.removeIf(t -> t.getId().equals(tareaId))) {
            throw DomainException.notFound("La tarea de enfoque no está planificada en este día.");
        }
    }

    public void quitarRutinaDiaria(UUID rutinaId) {
        validarDiaAbierto();
        if (!this.rutinasDiarias.removeIf(r -> r.getId().equals(rutinaId))) {
            throw DomainException.notFound("La rutina diaria no está planificada en este día.");
        }
    }

    public void cerrarDia(List<Reflexion> reflexiones) {
        if (this.diaCerrado) {
            throw DomainException.conflict("Este día ya se encuentra cerrado.");
        }
        if (reflexiones != null) {
            this.reflexiones.addAll(reflexiones);
        }
        this.diaCerrado = true;
    }

    private void validarDiaAbierto() {
        if (this.diaCerrado) {
            throw DomainException.conflict("No se puede modificar una planificación de un día cerrado.");
        }
    }
}

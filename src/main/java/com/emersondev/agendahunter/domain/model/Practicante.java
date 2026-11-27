package com.emersondev.agendahunter.domain.model;

import com.emersondev.agendahunter.domain.exception.DomainException;
import lombok.Getter;

import java.time.DateTimeException;
import java.time.ZoneId;
import java.util.UUID;

@Getter
public class Practicante {

    public static final String ZONA_HORARIA_DEFAULT = "America/Lima";

    private final UUID id;
    private String nombre;
    private final String email;
    private final String password;
    private String zonaHoraria;

    public Practicante(UUID id, String nombre, String email, String password) {
        this(id, nombre, email, password, ZONA_HORARIA_DEFAULT);
    }

    public Practicante(UUID id, String nombre, String email, String password, String zonaHoraria) {
        if (nombre == null || nombre.isBlank()) {
            throw new DomainException("El nombre del practicante es obligatorio.");
        }
        if (email == null || email.isBlank()) {
            throw new DomainException("El email del practicante es obligatorio.");
        }
        this.id = id != null ? id : UUID.randomUUID();
        this.nombre = nombre.trim();
        this.email = email.trim();
        this.password = password;
        this.zonaHoraria = (zonaHoraria != null && !zonaHoraria.isBlank()) ? zonaHoraria.trim() : ZONA_HORARIA_DEFAULT;
    }

    public void actualizarPerfil(String nuevoNombre, String nuevaZonaHoraria) {
        if (nuevoNombre != null) {
            if (nuevoNombre.isBlank()) {
                throw new DomainException("El nombre del practicante no puede estar vacío.");
            }
            this.nombre = nuevoNombre.trim();
        }
        if (nuevaZonaHoraria != null) {
            String trimmedZone = nuevaZonaHoraria.trim();
            try {
                ZoneId.of(trimmedZone);
            } catch (DateTimeException ex) {
                throw new DomainException("Zona horaria IANA inválida: " + trimmedZone);
            }
            this.zonaHoraria = trimmedZone;
        }
    }

    public ZoneId resolverZonaHoraria() {
        try {
            return ZoneId.of(this.zonaHoraria);
        } catch (DateTimeException ex) {
            return ZoneId.of(ZONA_HORARIA_DEFAULT);
        }
    }
}

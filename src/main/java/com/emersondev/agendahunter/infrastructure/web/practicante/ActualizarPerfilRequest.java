package com.emersondev.agendahunter.infrastructure.web.practicante;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ActualizarPerfilRequest {
    @Size(min = 1, max = 100, message = "El nombre debe tener entre 1 y 100 caracteres")
    private String nombre;

    @Size(min = 1, max = 100, message = "La zona horaria debe tener entre 1 y 100 caracteres")
    private String zonaHoraria;
}

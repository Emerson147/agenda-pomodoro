package com.emersondev.agendahunter.infrastructure.web.planificacion;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ReflexionDTO {
    @NotBlank(message = "La pregunta no puede estar vacía")
    @Size(max = 1000, message = "La pregunta no puede superar los 1000 caracteres")
    private String pregunta;

    @NotBlank(message = "La respuesta no puede estar vacía")
    @Size(max = 2000, message = "La respuesta no puede superar los 2000 caracteres")
    private String respuesta;
}

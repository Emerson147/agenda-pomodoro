package com.emersondev.agendahunter.infrastructure.web.tareaenfoque;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class IniciarCicloRequest {
    @Min(value = 1, message = "La duración del ciclo debe ser al menos 1 minuto")
    @Max(value = 180, message = "La duración del ciclo no puede superar 180 minutos")
    private Integer duracionMinutos;

    private String tipo;
}

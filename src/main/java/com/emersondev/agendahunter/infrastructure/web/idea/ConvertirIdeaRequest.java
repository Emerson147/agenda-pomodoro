package com.emersondev.agendahunter.infrastructure.web.idea;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ConvertirIdeaRequest {
    @NotBlank(message = "El tipo destino es obligatorio (RECORDATORIO, ENFOQUE o RUTINA)")
    private String tipo;

    @Min(value = 1, message = "Los pomodoros estimados deben ser al menos 1")
    @Max(value = 20, message = "Los pomodoros estimados no pueden superar 20")
    private Integer pomodorosEstimados;

    @Min(value = 1, message = "Las series totales deben ser al menos 1")
    @Max(value = 50, message = "Las series totales no pueden superar 50")
    private Integer seriesTotales;
}

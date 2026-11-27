package com.emersondev.agendahunter.infrastructure.web.tareaenfoque;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CrearTareaEnfoqueRequest {
    @NotBlank(message = "El título de la tarea no puede estar vacío")
    @Size(max = 255, message = "El título no puede superar los 255 caracteres")
    private String titulo;

    @Min(value = 1, message = "Los pomodoros estimados deben ser al menos 1")
    @Max(value = 20, message = "Los pomodoros estimados no pueden superar 20")
    private Integer pomodorosEstimados;
}

package com.emersondev.agendahunter.infrastructure.web.rutinadiaria;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CrearRutinaDiariaRequest {
    @NotBlank(message = "El título de la rutina no puede estar vacío")
    @Size(max = 255, message = "El título no puede superar los 255 caracteres")
    private String titulo;

    @Min(value = 1, message = "Las series totales deben ser al menos 1")
    @Max(value = 50, message = "Las series totales no pueden superar 50")
    private int seriesTotales;
}

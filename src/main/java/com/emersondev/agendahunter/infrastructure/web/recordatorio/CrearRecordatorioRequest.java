package com.emersondev.agendahunter.infrastructure.web.recordatorio;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CrearRecordatorioRequest {
    @NotBlank(message = "El título del recordatorio no puede estar vacío")
    @Size(max = 255, message = "El título no puede superar los 255 caracteres")
    private String titulo;
}

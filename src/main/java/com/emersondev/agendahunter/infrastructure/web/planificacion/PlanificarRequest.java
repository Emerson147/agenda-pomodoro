package com.emersondev.agendahunter.infrastructure.web.planificacion;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class PlanificarRequest {
    @NotNull(message = "El itemId es obligatorio")
    private UUID itemId;

    @NotNull(message = "La fecha es obligatoria")
    private LocalDate fecha;

    @Size(max = 50, message = "La fase del día no puede superar los 50 caracteres")
    private String faseDia;

    @Size(max = 50, message = "La hora programada no puede superar los 50 caracteres")
    private String horaProgramada;
}

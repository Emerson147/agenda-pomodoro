package com.emersondev.agendahunter.infrastructure.web.planificacion;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class CerrarDiaRequest {
    @NotNull(message = "La fecha es obligatoria")
    private LocalDate fecha;

    @Valid
    private List<ReflexionDTO> reflexiones;
}

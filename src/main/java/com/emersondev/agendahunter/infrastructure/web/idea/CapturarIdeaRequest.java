package com.emersondev.agendahunter.infrastructure.web.idea;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CapturarIdeaRequest {
    @NotBlank(message = "El contenido de la idea no puede estar vacío")
    @Size(max = 2000, message = "La idea no puede superar los 2000 caracteres")
    private String contenido;
}

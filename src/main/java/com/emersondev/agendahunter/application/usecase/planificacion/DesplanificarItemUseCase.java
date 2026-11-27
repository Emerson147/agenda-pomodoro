package com.emersondev.agendahunter.application.usecase.planificacion;

import com.emersondev.agendahunter.domain.exception.DomainException;
import com.emersondev.agendahunter.domain.model.CalendarioSiembra;
import com.emersondev.agendahunter.domain.repository.CalendarioSiembraRepository;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.util.Locale;
import java.util.UUID;

@RequiredArgsConstructor
public class DesplanificarItemUseCase {

    private final CalendarioSiembraRepository calendarioSiembraRepository;

    public void ejecutar(UUID practicanteId, LocalDate fecha, String tipo, UUID itemId) {
        CalendarioSiembra calendario = calendarioSiembraRepository.buscarPorPracticanteIdYFecha(practicanteId, fecha)
                .orElseThrow(() -> DomainException.notFound("No hay planificación para la fecha dada."));

        String tipoNorm = tipo != null ? tipo.trim().toUpperCase(Locale.ROOT) : "";
        switch (tipoNorm) {
            case "RECORDATORIO" -> calendario.quitarRecordatorio(itemId);
            case "ENFOQUE" -> calendario.quitarTareaEnfoque(itemId);
            case "RUTINA" -> calendario.quitarRutinaDiaria(itemId);
            default -> throw new DomainException("Tipo de ítem inválido. Valores permitidos: RECORDATORIO, ENFOQUE, RUTINA");
        }

        calendarioSiembraRepository.guardar(calendario);
    }
}

package com.emersondev.agendahunter.application.usecase.recordatorio;

import com.emersondev.agendahunter.domain.exception.DomainException;
import com.emersondev.agendahunter.domain.model.Recordatorio;
import com.emersondev.agendahunter.domain.repository.RecordatorioRepository;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class CompletarRecordatorioUseCase {
    private final RecordatorioRepository repository;

    public void ejecutar(UUID practicanteId, UUID id) {
        Recordatorio recordatorio = repository.buscarPorId(id)
                .orElseThrow(() -> DomainException.notFound("Recordatorio no encontrado."));
        if (!recordatorio.getPracticanteId().equals(practicanteId)) {
            throw DomainException.forbidden("No tienes permiso para completar este recordatorio.");
        }
        recordatorio.completar();
        repository.guardar(recordatorio);
    }
}

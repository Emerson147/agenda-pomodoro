package com.emersondev.agendahunter.application.usecase.recordatorio;

import com.emersondev.agendahunter.domain.exception.DomainException;
import com.emersondev.agendahunter.domain.model.Recordatorio;
import com.emersondev.agendahunter.domain.repository.RecordatorioRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class GestionarRecordatorioUseCase {
    private final RecordatorioRepository repository;

    public List<Recordatorio> listar(UUID practicanteId) {
        return repository.listarPorPracticante(practicanteId);
    }

    public Recordatorio actualizar(UUID practicanteId, UUID id, String nuevoTitulo) {
        Recordatorio recordatorio = obtenerPropio(practicanteId, id);
        recordatorio.actualizarTitulo(nuevoTitulo);
        repository.guardar(recordatorio);
        return recordatorio;
    }

    public void eliminar(UUID practicanteId, UUID id) {
        obtenerPropio(practicanteId, id);
        repository.eliminar(id);
    }

    private Recordatorio obtenerPropio(UUID practicanteId, UUID id) {
        Recordatorio recordatorio = repository.buscarPorId(id)
                .orElseThrow(() -> DomainException.notFound("Recordatorio no encontrado."));
        if (!recordatorio.getPracticanteId().equals(practicanteId)) {
            throw DomainException.forbidden("No tienes permiso para acceder a este recordatorio.");
        }
        return recordatorio;
    }
}

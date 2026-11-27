package com.emersondev.agendahunter.application.usecase.rutinadiaria;

import com.emersondev.agendahunter.domain.exception.DomainException;
import com.emersondev.agendahunter.domain.model.RutinaDiaria;
import com.emersondev.agendahunter.domain.repository.RutinaDiariaRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class GestionarRutinaDiariaUseCase {
    private final RutinaDiariaRepository repository;

    public List<RutinaDiaria> listar(UUID practicanteId) {
        return repository.listarPorPracticante(practicanteId);
    }

    public RutinaDiaria actualizar(UUID practicanteId, UUID id, String nuevoTitulo, int nuevasSeriesTotales) {
        RutinaDiaria rutina = obtenerPropia(practicanteId, id);
        rutina.actualizar(nuevoTitulo, nuevasSeriesTotales);
        repository.guardar(rutina);
        return rutina;
    }

    public void eliminar(UUID practicanteId, UUID id) {
        obtenerPropia(practicanteId, id);
        repository.eliminar(id);
    }

    private RutinaDiaria obtenerPropia(UUID practicanteId, UUID id) {
        RutinaDiaria rutina = repository.buscarPorId(id)
                .orElseThrow(() -> DomainException.notFound("Rutina diaria no encontrada."));
        if (!rutina.getPracticanteId().equals(practicanteId)) {
            throw DomainException.forbidden("No tienes permiso para acceder a esta rutina.");
        }
        return rutina;
    }
}

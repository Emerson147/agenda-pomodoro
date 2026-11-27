package com.emersondev.agendahunter.application.usecase.practicante;

import com.emersondev.agendahunter.domain.exception.DomainException;
import com.emersondev.agendahunter.domain.model.Practicante;
import com.emersondev.agendahunter.domain.repository.PracticanteRepository;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class ActualizarPerfilUseCase {

    private final PracticanteRepository practicanteRepository;

    public Practicante ejecutar(UUID practicanteId, String nuevoNombre, String nuevaZonaHoraria) {
        if (nuevoNombre == null && nuevaZonaHoraria == null) {
            throw new DomainException("Debes indicar al menos un campo a actualizar (nombre o zonaHoraria).");
        }

        Practicante practicante = practicanteRepository.buscarPorId(practicanteId)
                .orElseThrow(() -> DomainException.notFound("No existe el practicante."));

        practicante.actualizarPerfil(nuevoNombre, nuevaZonaHoraria);
        practicanteRepository.guardar(practicante);
        return practicante;
    }
}

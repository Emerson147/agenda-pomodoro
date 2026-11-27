package com.emersondev.agendahunter.application.usecase.planificacion;

import com.emersondev.agendahunter.domain.exception.DomainException;
import com.emersondev.agendahunter.domain.model.CalendarioSiembra;
import com.emersondev.agendahunter.domain.model.Practicante;
import com.emersondev.agendahunter.domain.model.Reflexion;
import com.emersondev.agendahunter.domain.repository.CalendarioSiembraRepository;
import com.emersondev.agendahunter.domain.repository.PracticanteRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

public class CerrarDiaUseCase {

    private final CalendarioSiembraRepository calendarioSiembraRepository;
    private final PracticanteRepository practicanteRepository;
    private final Clock clock;

    public CerrarDiaUseCase(
            CalendarioSiembraRepository calendarioSiembraRepository,
            PracticanteRepository practicanteRepository,
            Clock clock
    ) {
        this.calendarioSiembraRepository = calendarioSiembraRepository;
        this.practicanteRepository = practicanteRepository;
        this.clock = clock;
    }

    public void ejecutar(UUID practicanteId, LocalDate fecha, List<Reflexion> reflexiones) {
        ZoneId zonaUsuario = practicanteRepository.buscarPorId(practicanteId)
                .map(Practicante::resolverZonaHoraria)
                .orElse(ZoneId.of(Practicante.ZONA_HORARIA_DEFAULT));

        LocalDate hoyLocal = LocalDate.now(clock.withZone(zonaUsuario));
        if (fecha.isAfter(hoyLocal)) {
            throw new DomainException("No puedes cerrar una fecha futura.");
        }

        CalendarioSiembra calendario = calendarioSiembraRepository.buscarPorPracticanteIdYFecha(practicanteId, fecha)
                .orElseThrow(() -> DomainException.notFound("No hay planificación para la fecha dada."));

        calendario.cerrarDia(reflexiones);
        calendarioSiembraRepository.guardar(calendario);
    }
}

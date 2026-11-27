package com.emersondev.agendahunter.application.usecase.planificacion;

import com.emersondev.agendahunter.domain.model.CalendarioSiembra;
import com.emersondev.agendahunter.domain.model.Practicante;
import com.emersondev.agendahunter.domain.repository.CalendarioSiembraRepository;
import com.emersondev.agendahunter.domain.repository.PracticanteRepository;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
public class CerrarDiasGlobalUseCase {

    private final CalendarioSiembraRepository calendarioSiembraRepository;
    private final PracticanteRepository practicanteRepository;
    private final Clock clock;

    public CerrarDiasGlobalUseCase(
            CalendarioSiembraRepository calendarioSiembraRepository,
            PracticanteRepository practicanteRepository,
            Clock clock
    ) {
        this.calendarioSiembraRepository = calendarioSiembraRepository;
        this.practicanteRepository = practicanteRepository;
        this.clock = clock;
    }

    public int ejecutar() {
        // UTC+14 es el huso mas adelantado; cubrir hasta hoyUTC + 1 asegura no perder ninguna zona horaria
        LocalDate fechaLimiteUtc = LocalDate.now(clock.withZone(ZoneOffset.UTC)).plusDays(1);
        List<CalendarioSiembra> calendariosAbiertos = calendarioSiembraRepository.buscarAbiertosHastaFecha(fechaLimiteUtc);

        if (calendariosAbiertos.isEmpty()) {
            return 0;
        }

        Set<UUID> practicanteIds = calendariosAbiertos.stream()
                .map(CalendarioSiembra::getPracticanteId)
                .collect(Collectors.toSet());

        Map<UUID, ZoneId> zonasPorPracticante = practicanteRepository.buscarPorIds(practicanteIds).stream()
                .collect(Collectors.toMap(Practicante::getId, Practicante::resolverZonaHoraria));

        ZoneId defaultZone = ZoneId.of(Practicante.ZONA_HORARIA_DEFAULT);
        int cerrados = 0;
        int fallidos = 0;

        for (CalendarioSiembra calendario : calendariosAbiertos) {
            ZoneId zonaUsuario = zonasPorPracticante.getOrDefault(calendario.getPracticanteId(), defaultZone);
            LocalDate hoyLocal = LocalDate.now(clock.withZone(zonaUsuario));

            if (calendario.getFecha().isBefore(hoyLocal)) {
                try {
                    calendario.cerrarDia(List.of());
                    calendarioSiembraRepository.guardar(calendario);
                    cerrados++;
                } catch (Exception e) {
                    fallidos++;
                    log.error("Error cerrando calendario {} (fecha {}) para practicante {}",
                            calendario.getId(), calendario.getFecha(), calendario.getPracticanteId(), e);
                }
            }
        }

        if (cerrados > 0 || fallidos > 0) {
            log.info("Cierre automático completado: {} cerrados, {} fallidos", cerrados, fallidos);
        }
        return cerrados;
    }
}

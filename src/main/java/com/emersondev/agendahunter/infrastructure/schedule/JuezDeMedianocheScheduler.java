package com.emersondev.agendahunter.infrastructure.schedule;

import com.emersondev.agendahunter.application.usecase.planificacion.CerrarDiasGlobalUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class JuezDeMedianocheScheduler {

    private final CerrarDiasGlobalUseCase cerrarDiasGlobalUseCase;

    // ponytail: single-instance schedule; add ShedLock or PostgreSQL advisory lock when scaling to >1 replica
    @Scheduled(cron = "0 */15 * * * ?")
    public void ejecutarCierreDiario() {
        try {
            int cerrados = cerrarDiasGlobalUseCase.ejecutar();
            if (cerrados > 0) {
                log.info("Juez de Medianoche cerró {} calendarios vencidos.", cerrados);
            }
        } catch (Exception ex) {
            log.error("Fallo inesperado en JuezDeMedianocheScheduler", ex);
        }
    }
}

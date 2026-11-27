package com.emersondev.agendahunter.application.usecase.idea;

import com.emersondev.agendahunter.domain.exception.DomainException;
import com.emersondev.agendahunter.domain.model.Idea;
import com.emersondev.agendahunter.domain.model.Recordatorio;
import com.emersondev.agendahunter.domain.model.RutinaDiaria;
import com.emersondev.agendahunter.domain.model.TareaEnfoque;
import com.emersondev.agendahunter.domain.repository.IdeaRepository;
import com.emersondev.agendahunter.domain.repository.RecordatorioRepository;
import com.emersondev.agendahunter.domain.repository.RutinaDiariaRepository;
import com.emersondev.agendahunter.domain.repository.TareaEnfoqueRepository;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.Locale;
import java.util.UUID;

@RequiredArgsConstructor
public class ConvertirIdeaUseCase {

    public record ResultadoConversion(String tipo, UUID itemId) {}

    private static final int MAX_TITULO_LEN = 255;

    private final IdeaRepository ideaRepository;
    private final RecordatorioRepository recordatorioRepository;
    private final TareaEnfoqueRepository tareaEnfoqueRepository;
    private final RutinaDiariaRepository rutinaDiariaRepository;

    public ResultadoConversion ejecutar(UUID practicanteId, UUID ideaId, String tipoDestino,
                                        Integer pomodorosEstimados, Integer seriesTotales) {
        Idea idea = ideaRepository.buscarPorId(ideaId)
                .orElseThrow(() -> DomainException.notFound("La idea no existe."));

        if (!idea.getPracticanteId().equals(practicanteId)) {
            throw DomainException.forbidden("No tienes permiso para convertir esta idea.");
        }

        idea.procesar();

        String titulo = truncarTitulo(idea.getContenido());
        String tipo = tipoDestino != null ? tipoDestino.trim().toUpperCase(Locale.ROOT) : "";
        UUID itemId;

        switch (tipo) {
            case "RECORDATORIO" -> {
                Recordatorio rec = new Recordatorio(UUID.randomUUID(), practicanteId, titulo, false, null, null);
                recordatorioRepository.guardar(rec);
                itemId = rec.getId();
            }
            case "ENFOQUE" -> {
                int pomodoros = pomodorosEstimados != null ? pomodorosEstimados : 1;
                TareaEnfoque tarea = new TareaEnfoque(UUID.randomUUID(), practicanteId, titulo, false, pomodoros, new ArrayList<>(), null, null);
                tareaEnfoqueRepository.guardar(tarea);
                itemId = tarea.getId();
            }
            case "RUTINA" -> {
                int series = seriesTotales != null ? seriesTotales : 1;
                RutinaDiaria rutina = new RutinaDiaria(UUID.randomUUID(), practicanteId, titulo, series, 0, null, null);
                rutinaDiariaRepository.guardar(rutina);
                itemId = rutina.getId();
            }
            default -> throw new DomainException("Tipo destino inválido. Valores permitidos: RECORDATORIO, ENFOQUE, RUTINA");
        }

        ideaRepository.guardar(idea);
        return new ResultadoConversion(tipo, itemId);
    }

    private static String truncarTitulo(String contenido) {
        String limpio = contenido.trim();
        return limpio.length() <= MAX_TITULO_LEN ? limpio : limpio.substring(0, MAX_TITULO_LEN);
    }
}

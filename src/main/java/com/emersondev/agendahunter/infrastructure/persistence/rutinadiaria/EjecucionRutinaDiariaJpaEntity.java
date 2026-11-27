package com.emersondev.agendahunter.infrastructure.persistence.rutinadiaria;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "rutina_ejecuciones_diarias")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EjecucionRutinaDiariaJpaEntity {
    @Id
    private UUID id;

    @Column(name = "rutina_id", nullable = false)
    private UUID rutinaId;

    @Column(name = "practicante_id", nullable = false)
    private UUID practicanteId;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(name = "series_completadas", nullable = false)
    private int seriesCompletadas;

    @Column(name = "fase_dia", length = 50)
    private String faseDia;

    @Column(name = "hora_programada", length = 50)
    private String horaProgramada;
}

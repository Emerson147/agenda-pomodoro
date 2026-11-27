package com.emersondev.agendahunter.infrastructure.persistence.rutinadiaria;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.UUID;

@Entity
@Table(name = "rutinas_diarias")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RutinaDiariaJpaEntity {
    @Id
    private UUID id;

    @Column(name = "practicante_id", nullable = false)
    private UUID practicanteId;

    @Column(nullable = false)
    private String titulo;

    @Column(name = "series_totales", nullable = false)
    private int seriesTotales;

    @Column(name = "series_completadas", nullable = false)
    private int seriesCompletadas;

    @Column(name = "fase_dia", length = 50)
    private String faseDia;

    @Column(name = "hora_programada", length = 50)
    private String horaProgramada;
}

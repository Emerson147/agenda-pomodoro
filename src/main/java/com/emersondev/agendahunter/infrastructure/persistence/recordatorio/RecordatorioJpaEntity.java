package com.emersondev.agendahunter.infrastructure.persistence.recordatorio;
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
@Table(name = "recordatorios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RecordatorioJpaEntity {
    @Id
    private UUID id;

    @Column(name = "practicante_id", nullable = false)
    private UUID practicanteId;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private boolean completado;

    @Column(name = "fase_dia", length = 50)
    private String faseDia;

    @Column(name = "hora_programada", length = 50)
    private String horaProgramada;
}

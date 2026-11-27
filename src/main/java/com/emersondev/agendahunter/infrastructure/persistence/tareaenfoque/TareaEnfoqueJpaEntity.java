package com.emersondev.agendahunter.infrastructure.persistence.tareaenfoque;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "tareas_enfoque")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TareaEnfoqueJpaEntity {
    @Id
    private UUID id;

    @Column(name = "practicante_id", nullable = false)
    private UUID practicanteId;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private boolean completado;
    
    @Column(name = "pomodoros_estimados", nullable = false, columnDefinition = "integer default 1")
    private int pomodorosEstimados = 1;
    
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
    @JoinColumn(name = "tarea_enfoque_id")
    @OrderBy("horaInicio ASC")
    private List<CicloEnfoqueJpaEntity> ciclos;

    @Column(name = "fase_dia", length = 50)
    private String faseDia;

    @Column(name = "hora_programada", length = 50)
    private String horaProgramada;
}

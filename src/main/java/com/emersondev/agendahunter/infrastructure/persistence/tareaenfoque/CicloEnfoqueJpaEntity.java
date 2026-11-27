package com.emersondev.agendahunter.infrastructure.persistence.tareaenfoque;
import com.emersondev.agendahunter.domain.model.EstadoCiclo;
import com.emersondev.agendahunter.domain.model.TipoCiclo;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ciclos_enfoque")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CicloEnfoqueJpaEntity {
    @Id
    private UUID id;

    @Column(name = "hora_inicio", nullable = false)
    private LocalDateTime horaInicio;

    @Column(name = "hora_fin")
    private LocalDateTime horaFin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoCiclo estado;
    
    @Column(name = "duracion_minutos", nullable = false)
    private int duracionMinutos;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private TipoCiclo tipo;
}

CREATE TABLE rutina_ejecuciones_diarias (
    id UUID PRIMARY KEY,
    rutina_id UUID NOT NULL,
    practicante_id UUID NOT NULL,
    fecha DATE NOT NULL,
    series_completadas INT NOT NULL DEFAULT 0,
    fase_dia VARCHAR(50),
    hora_programada VARCHAR(50),
    CONSTRAINT fk_red_rutina FOREIGN KEY (rutina_id) REFERENCES rutinas_diarias(id) ON DELETE CASCADE,
    CONSTRAINT fk_red_practicante FOREIGN KEY (practicante_id) REFERENCES practicantes(id) ON DELETE CASCADE,
    CONSTRAINT uq_rutina_ejecucion_fecha UNIQUE (rutina_id, fecha),
    CONSTRAINT chk_rutina_ejecucion_series CHECK (series_completadas >= 0)
);

CREATE INDEX idx_rutina_ejecuciones_practicante_fecha
    ON rutina_ejecuciones_diarias (practicante_id, fecha);

-- Backfill existing planned routines so historical progress is preserved
INSERT INTO rutina_ejecuciones_diarias (id, rutina_id, practicante_id, fecha, series_completadas, fase_dia, hora_programada)
SELECT gen_random_uuid(), r.id, p.practicante_id, p.fecha, r.series_completadas, r.fase_dia, r.hora_programada
FROM planificacion_rutinas pr
JOIN planificaciones p ON p.id = pr.planificacion_id
JOIN rutinas_diarias r ON r.id = pr.rutina_id
ON CONFLICT (rutina_id, fecha) DO NOTHING;

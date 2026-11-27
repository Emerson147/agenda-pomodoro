-- 1. Fix invalid IANA timezone default and existing rows from V3
UPDATE practicantes
SET zona_horaria = 'America/Lima'
WHERE zona_horaria = 'America/Peru/Lima';

ALTER TABLE practicantes
    ALTER COLUMN zona_horaria SET DEFAULT 'America/Lima';

-- 2. Normalize emails and enforce NOT NULL + uniqueness on practicantes
UPDATE practicantes
SET email = LOWER(TRIM(email))
WHERE email IS NOT NULL;

ALTER TABLE practicantes
    ALTER COLUMN nombre SET NOT NULL,
    ALTER COLUMN email SET NOT NULL,
    ALTER COLUMN password SET NOT NULL;

ALTER TABLE practicantes
    ADD CONSTRAINT uq_practicantes_email UNIQUE (email);

CREATE UNIQUE INDEX uq_practicantes_email_lower ON practicantes (LOWER(email));

-- 3. Enforce NOT NULL and Foreign Keys to practicantes
ALTER TABLE recordatorios
    ALTER COLUMN practicante_id SET NOT NULL,
    ALTER COLUMN titulo SET NOT NULL,
    ADD CONSTRAINT fk_recordatorios_practicante
        FOREIGN KEY (practicante_id) REFERENCES practicantes(id) ON DELETE CASCADE;

ALTER TABLE rutinas_diarias
    ALTER COLUMN practicante_id SET NOT NULL,
    ALTER COLUMN titulo SET NOT NULL,
    ADD CONSTRAINT fk_rutinas_practicante
        FOREIGN KEY (practicante_id) REFERENCES practicantes(id) ON DELETE CASCADE,
    ADD CONSTRAINT chk_rutinas_series
        CHECK (series_totales > 0 AND series_completadas >= 0 AND series_completadas <= series_totales);

ALTER TABLE tareas_enfoque
    ALTER COLUMN practicante_id SET NOT NULL,
    ALTER COLUMN titulo SET NOT NULL,
    ADD CONSTRAINT fk_tareas_practicante
        FOREIGN KEY (practicante_id) REFERENCES practicantes(id) ON DELETE CASCADE,
    ADD CONSTRAINT chk_tareas_pomodoros_estimados
        CHECK (pomodoros_estimados >= 1);

ALTER TABLE ciclos_enfoque
    ALTER COLUMN hora_inicio SET NOT NULL,
    ALTER COLUMN estado SET NOT NULL,
    ADD CONSTRAINT chk_ciclos_duracion CHECK (duracion_minutos > 0),
    ADD CONSTRAINT chk_ciclos_tipo CHECK (tipo IN ('ENFOQUE', 'RECESO')),
    ADD CONSTRAINT chk_ciclos_estado CHECK (estado IN ('EN_CURSO', 'COMPLETADO', 'INTERRUMPIDO'));

ALTER TABLE planificaciones
    ALTER COLUMN practicante_id SET NOT NULL,
    ALTER COLUMN fecha SET NOT NULL,
    ADD CONSTRAINT fk_planificaciones_practicante
        FOREIGN KEY (practicante_id) REFERENCES practicantes(id) ON DELETE CASCADE,
    ADD CONSTRAINT uq_planificaciones_practicante_fecha
        UNIQUE (practicante_id, fecha);

-- 4. Prevent duplicate links in join tables
ALTER TABLE planificacion_recordatorios
    ADD CONSTRAINT uq_planificacion_recordatorios UNIQUE (planificacion_id, recordatorio_id);

ALTER TABLE planificacion_tareas_enfoque
    ADD CONSTRAINT uq_planificacion_tareas_enfoque UNIQUE (planificacion_id, tarea_enfoque_id);

ALTER TABLE planificacion_rutinas
    ADD CONSTRAINT uq_planificacion_rutinas UNIQUE (planificacion_id, rutina_id);

-- 5. Remove redundant index from V4 and add missing query/FK indexes
DROP INDEX IF EXISTS idx_refresh_tokens_token;

CREATE INDEX idx_recordatorios_practicante ON recordatorios (practicante_id);
CREATE INDEX idx_rutinas_practicante ON rutinas_diarias (practicante_id);
CREATE INDEX idx_tareas_practicante ON tareas_enfoque (practicante_id);
CREATE INDEX idx_ciclos_tarea ON ciclos_enfoque (tarea_enfoque_id);
CREATE INDEX idx_planificaciones_fecha_cerrado ON planificaciones (fecha, dia_cerrado);
CREATE INDEX idx_ideas_practicante_pendientes ON ideas (practicante_id) WHERE procesada = FALSE;
CREATE INDEX idx_reflexiones_calendario ON reflexiones_diarias (calendario_id);
CREATE INDEX idx_refresh_tokens_expiry ON refresh_tokens (expiry_date);

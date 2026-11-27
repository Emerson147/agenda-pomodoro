-- Ensure deleting tasks, reminders, routines, or plans cleanly cascades join-table and cycle rows
ALTER TABLE ciclos_enfoque
    DROP CONSTRAINT fk_ciclos_tarea,
    ADD CONSTRAINT fk_ciclos_tarea
        FOREIGN KEY (tarea_enfoque_id) REFERENCES tareas_enfoque(id) ON DELETE CASCADE;

ALTER TABLE planificacion_recordatorios
    DROP CONSTRAINT fk_pr_planificacion,
    DROP CONSTRAINT fk_pr_recordatorio,
    ADD CONSTRAINT fk_pr_planificacion
        FOREIGN KEY (planificacion_id) REFERENCES planificaciones(id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_pr_recordatorio
        FOREIGN KEY (recordatorio_id) REFERENCES recordatorios(id) ON DELETE CASCADE;

ALTER TABLE planificacion_tareas_enfoque
    DROP CONSTRAINT fk_pte_planificacion,
    DROP CONSTRAINT fk_pte_tarea,
    ADD CONSTRAINT fk_pte_planificacion
        FOREIGN KEY (planificacion_id) REFERENCES planificaciones(id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_pte_tarea
        FOREIGN KEY (tarea_enfoque_id) REFERENCES tareas_enfoque(id) ON DELETE CASCADE;

ALTER TABLE planificacion_rutinas
    DROP CONSTRAINT fk_prut_planificacion,
    DROP CONSTRAINT fk_prut_rutina,
    ADD CONSTRAINT fk_prut_planificacion
        FOREIGN KEY (planificacion_id) REFERENCES planificaciones(id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_prut_rutina
        FOREIGN KEY (rutina_id) REFERENCES rutinas_diarias(id) ON DELETE CASCADE;

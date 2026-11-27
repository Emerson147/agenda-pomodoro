# Agenda Hunter (Zen Edition) — Documentación Maestra de Arquitectura

Este documento describe la arquitectura real, el modelo de dominio, la seguridad y el contrato HTTP vigente de **Agenda Hunter (Zen Edition)**.

---

## 1. Visión de Producto

Agenda Hunter es un backend de productividad profunda basado en **enfoque sin fricción** (modo Zen minimalista, sin capas RPG):

1. **Planificación anti-burnout (`CalendarioSiembra`):** Limita la carga cognitiva diaria a un máximo de **5 tareas diarias** (recordatorios + tareas de enfoque) y **2 tareas de enfoque** por día.
2. **Tridente de acción:**
   - **Recordatorios (`Recordatorio`):** Acciones rápidas de un paso.
   - **Tareas de Enfoque (`TareaEnfoque` + `CicloEnfoque`):** Trabajo profundo por ciclos Pomodoro (`ENFOQUE` / `RECESO`) con el backend como árbitro del tiempo real.
   - **Rutinas Diarias (`RutinaDiaria` + `EjecucionRutinaDiaria`):** Hábitos recurrentes medidos por series, con progreso independiente por fecha.
3. **Buzón de Ideas (`Idea`):** Captura rápida durante el foco para procesar, descartar o convertir después en recordatorio, tarea de enfoque o rutina.
4. **Cierre del Día y Diario (`Reflexion`):** Al cerrar una jornada (manualmente con reflexiones o automáticamente por el scheduler según la zona horaria del usuario), la planificación queda sellada como historial inmutable.

---

## 2. Arquitectura Hexagonal

```text
com.emersondev.agendahunter
├── domain           (Java puro: modelos, invariantes, excepciones tipadas, puertos)
│   ├── exception    (DomainException con Tipo: BAD_REQUEST, UNAUTHORIZED, FORBIDDEN, NOT_FOUND, CONFLICT)
│   ├── model        (Practicante, CalendarioSiembra, TareaEnfoque, CicloEnfoque, Recordatorio, RutinaDiaria, EjecucionRutinaDiaria, Idea, Reflexion)
│   ├── repository   (Puertos de salida)
│   └── service      (GeneradorPreguntasDiario)
├── application      (Casos de uso: orquestación de reglas, propiedad y Clock)
│   └── usecase      (idea, planificacion, practicante, recordatorio, rutinadiaria, tareaenfoque)
└── infrastructure   (Spring Boot, JPA, Flyway, JWT, Scheduler, REST)
    ├── config       (UseCaseConfig, SecurityConfig, JwtService, JwtAuthenticationFilter)
    ├── persistence  (Entidades JPA LAZY, adaptadores transaccionales, RefreshTokenService)
    ├── schedule     (JuezDeMedianocheScheduler cada 15 min)
    └── web          (Controllers, DTOs tipados con @Valid, GlobalExceptionHandler)
```

**Regla de dependencias:** `infrastructure` -> `application` -> `domain`. Ningún controller accede directamente a repositorios ni expone entidades de dominio crudas.

---

## 3. Reglas Clave de Dominio y Operación

- **Pomodoro (`TareaEnfoque` / `CicloEnfoque`):**
  - Duración válida: `1..180` minutos (por defecto 25).
  - Un usuario solo puede tener **un ciclo `EN_CURSO` a la vez** (ni en la misma tarea ni en otra).
  - Para completar un ciclo deben haber transcurrido al menos `duracionMinutos` según `Clock`.
  - Un ciclo activo puede interrumpirse (`INTERRUMPIDO`); no se puede completar ni eliminar una tarea mientras tenga un ciclo `EN_CURSO`.
- **Planificación y cierre (`CalendarioSiembra`):**
  - Un día cerrado (`diaCerrado = true`) rechaza nuevas planificaciones, desplanificaciones y marcado de series (`409 Conflict`).
  - No se permiten ítems duplicados en el mismo día ni cerrar fechas futuras.
  - `JuezDeMedianocheScheduler` corre cada 15 minutos (`0 */15 * * * ?`), consulta únicamente calendarios abiertos y cierra aquellos cuya fecha es anterior al día local calculado con la `zonaHoraria` IANA de cada practicante.
- **Rutinas por día (`EjecucionRutinaDiaria`):**
  - `rutinas_diarias` almacena la definición y `rutina_ejecuciones_diarias` almacena el progreso diario `(rutina_id, fecha)`, preservando el historial entre días.

---

## 4. Seguridad, Autenticación y Base de Datos

- **JWT + Refresh Tokens:**
  - `Access Token` JWT HS256 (claim `typ: "access"`, 15 min por defecto) validado en un único parseo dentro de `JwtAuthenticationFilter`. Tokens expirados o inválidos limpian el `SecurityContext` sin producir errores `500`.
  - `Refresh Token` aleatorio de 256 bits (`SecureRandom`), almacenado como **hash SHA-256** en `refresh_tokens`, con rotación y eliminación garantizada al expirar (`noRollbackFor = DomainException.class`).
  - `/api/auth/registro`, `/api/auth/login` y `/api/auth/refresh` son públicos; `/api/auth/logout` y el resto de rutas requieren autenticación.
- **Prevención estricta de IDOR:**
  - Ningún endpoint acepta `practicanteId` del cliente; siempre se extrae vía `@AuthenticationPrincipal PracticanteUserDetails` y cada caso de uso verifica pertenencia antes de mutar o guardar.
- **Base de datos y Flyway:**
  - `spring.jpa.hibernate.ddl-auto: validate` con migraciones versionadas (`V1`–`V13`), sin `clean-on-validation-error`.
  - Constraints `UNIQUE` en `practicantes(email)` (normalizado en minúsculas), `planificaciones(practicante_id, fecha)`, `rutina_ejecuciones_diarias(rutina_id, fecha)` y tablas puente, FKs con `ON DELETE CASCADE` e índices en columnas de consulta frecuente.
  - Credenciales, secreto JWT y orígenes CORS externalizados vía variables de entorno (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `CORS_ALLOWED_ORIGINS`).

---

## 5. Mapa de Endpoints REST

### Auth (`/api/auth`)
- `POST /api/auth/registro` (`201`) — Registro con email normalizado y validación de contraseña (`8..72` caracteres).
- `POST /api/auth/login` (`200`) — Autenticación y entrega de tokens + perfil.
- `POST /api/auth/refresh` (`200`) — Rotación de refresh token.
- `POST /api/auth/logout` (`204`, autenticado) — Revocación de refresh tokens del usuario.

### Perfil (`/api/practicantes`)
- `GET /api/practicantes/me` (`200`) — Obtener perfil del usuario autenticado.
- `PATCH /api/practicantes/me` (`200`) — Actualizar `nombre` y/o `zonaHoraria` (validada contra `ZoneId`).

### Recordatorios (`/api/v1/recordatorios`)
- `GET /api/v1/recordatorios` (`200`) — Listar recordatorios del usuario.
- `POST /api/v1/recordatorios` (`201`) — Crear recordatorio.
- `PUT /api/v1/recordatorios/{id}` (`200`) — Editar título.
- `DELETE /api/v1/recordatorios/{id}` (`204`) — Eliminar recordatorio.
- `POST /api/v1/recordatorios/{id}/completar` (`200`) — Marcar completado.

### Rutinas Diarias (`/api/v1/rutinas`)
- `GET /api/v1/rutinas` (`200`) — Listar rutinas del usuario.
- `POST /api/v1/rutinas` (`201`) — Crear rutina (`seriesTotales` entre 1 y 50).
- `PUT /api/v1/rutinas/{id}` (`200`) — Editar título y series totales.
- `DELETE /api/v1/rutinas/{id}` (`204`) — Eliminar rutina.
- `POST /api/v1/rutinas/{id}/marcar-serie?fecha=YYYY-MM-DD` (`200`) — Sumar una serie completada para la fecha indicada (por defecto, hoy según zona horaria del usuario).

### Tareas de Enfoque y Pomodoro (`/api/v1/tareas-enfoque`)
- `GET /api/v1/tareas-enfoque` (`200`) — Listar tareas con sus ciclos y métricas.
- `GET /api/v1/tareas-enfoque/ciclo-activo` (`200` / `204`) — Consultar el ciclo Pomodoro `EN_CURSO` y sus `segundosRestantes`.
- `POST /api/v1/tareas-enfoque` (`201`) — Crear tarea de enfoque (`pomodorosEstimados` entre 1 y 20).
- `PUT /api/v1/tareas-enfoque/{id}` (`200`) — Editar título y estimación.
- `DELETE /api/v1/tareas-enfoque/{id}` (`204`) — Eliminar tarea (si no tiene ciclo en curso).
- `POST /api/v1/tareas-enfoque/{id}/iniciar-ciclo` (`200`) — Iniciar ciclo (`ENFOQUE` o `RECESO`, `1..180` min).
- `POST /api/v1/tareas-enfoque/{id}/completar-ciclo` (`200`) — Completar ciclo tras cumplirse la duración.
- `POST /api/v1/tareas-enfoque/{id}/interrumpir-ciclo` (`200`) — Marcar ciclo activo como `INTERRUMPIDO`.
- `POST /api/v1/tareas-enfoque/{id}/completar` (`200`) — Marcar la tarea de enfoque como completada.

### Planificación y Diario (`/api/v1/planificacion`)
- `GET /api/v1/planificacion/preguntas-cierre` (`200`) — Obtener 3 preguntas de reflexión diaria.
- `GET /api/v1/planificacion/agenda/{fecha}` (`200` / `404`) — Obtener agenda del día (incluye `diaCerrado`, `items` y `reflexiones`).
- `GET /api/v1/planificacion/historial?desde=YYYY-MM-DD&hasta=YYYY-MM-DD` (`200`) — Consultar historial/diario (máximo 90 días).
- `POST /api/v1/planificacion/recordatorio` (`200`) — Planificar recordatorio en una fecha.
- `POST /api/v1/planificacion/enfoque` (`200`) — Planificar tarea de enfoque en una fecha.
- `POST /api/v1/planificacion/rutina` (`200`) — Planificar rutina diaria en una fecha.
- `DELETE /api/v1/planificacion/agenda/{fecha}/items/{tipo}/{itemId}` (`204`) — Desplanificar un ítem de un día abierto.
- `POST /api/v1/planificacion/cerrar-dia` (`200`) — Sellar el día con reflexiones opcionales.

### Buzón de Ideas (`/api/ideas`)
- `GET /api/ideas/pendientes` (`200`) — Listar ideas pendientes (más recientes primero).
- `POST /api/ideas` (`201`) — Capturar una idea.
- `PUT /api/ideas/{id}/procesar` (`204`) — Marcar idea como procesada.
- `POST /api/ideas/{id}/convertir` (`201`) — Convertir idea en `RECORDATORIO`, `ENFOQUE` o `RUTINA` y marcarla procesada.
- `DELETE /api/ideas/{id}` (`204`) — Eliminar idea.

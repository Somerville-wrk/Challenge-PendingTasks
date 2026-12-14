# Challenge 06 — Cola de Tareas Asíncronas en Segundo Plano (`PendingTask`)

Microservicio de gestión de cursos, inscripciones y cierre contable/emisión de actas en segundo plano, desarrollado en **Java 21** y **Spring Boot 3.4.5** aplicando **Clean Architecture (Hexagonal)**, **Vertical Slices**, **SOLID** y **TDD estricto**.

Las operaciones costosas (cierre de acta de un curso) no bloquean el hilo HTTP: la API persiste la tarea en estado `PENDING`, responde inmediatamente **`202 Accepted`** con la cabecera `Location: /api/tasks/{taskId}` y delega el procesamiento a un worker asíncrono (`@Async` + `ThreadPoolTaskExecutor`) que transiciona el ciclo de vida **`PENDING -> PROCESSING -> COMPLETED | FAILED`** consultable mediante *polling*.

---

## Arquitectura

Proyecto Maven multi-módulo con regla de dependencia estricta hacia el interior:

```text
challenge-pending-tasks/
├── pom.xml                    # POM padre (Java 21, Spring Boot 3.4.5, sin dependencias globales)
├── core/                      # 100% Java 21 puro (cero imports de Spring, JPA, Jackson o Servlet)
│   └── src/main/java/ar/edu/undec/pendingtasks/core/
│       ├── dominio/           # Entidades ricas (Curso, Inscripcion, PendingTask), enums y ResumenCierreActa
│       ├── excepcion/         # Jerarquía DominioException y reglas de negocio
│       ├── puerto/
│       │   ├── entrada/       # Puertos *Input (1 por caso de uso)
│       │   └── salida/        # Repositorios, TaskDispatcherPort, SerializadorResultadoPort
│       └── casodeuso/         # 5 Casos de Uso y Command records
└── adapter/                   # Infraestructura Spring Boot
    └── src/main/java/ar/edu/undec/pendingtasks/adapter/
        ├── configuracion/     # CasosDeUsoConfig (@Bean) y AsyncConfig (@EnableAsync + ThreadPoolTaskExecutor)
        ├── asincrono/         # TaskDispatcherAdapter (afterCommit), AsyncTaskExecutor (@Async), SerializadorResultadoAdapter
        ├── persistencia/      # Entidades JPA, JpaRepositories, DataMappers y RepositorioAdapters
        └── web/               # Vertical Slices (1 controller por caso de uso), DTOs record, ServiceMappers y GlobalExceptionHandler
```

### Principios aplicados
- **Pureza del `core`:** validada por compilación e inspección de imports (`java.*` y `core.*` únicamente).
- **Vertical Slices en la capa REST:** cada endpoint tiene su propio controlador inyectando únicamente su puerto `*Input` (`CrearCursoController`, `InscribirEstudianteController`, `SolicitarCierreActaCursoController`, `ConsultarEstadoTareaController`).
- **Doble mapeo:** separación estricta entre `*ServiceMapper` (Web ↔ Dominio/Command) y `*DataMapper` (Dominio ↔ JPA).
- **Desacoplamiento asíncrono seguro:** `TaskDispatcherAdapter` resguarda la visibilidad transaccional (`afterCommit` si existe transacción activa) y delega en `AsyncTaskExecutor` (`@Async("pendingTaskExecutor")`), respaldado por un `ThreadPoolTaskExecutor` dedicado con `CallerRunsPolicy` y *graceful shutdown*.

---

## Stack Tecnológico

- **Lenguaje:** Java 21
- **Framework:** Spring Boot 3.4.5 (Web, Data JPA, Validation, Async)
- **Build:** Maven Multi-módulo (`core`, `adapter`)
- **Base de datos:** PostgreSQL 16 (producción/local) y H2 en modo PostgreSQL (tests)
- **Testing:** JUnit 5, Mockito, Spring Boot Test (`@DataJpaTest`, `@WebMvcTest`, `@SpringBootTest`, `MockMvc`) y Awaitility

---

## Ejecución de Tests (161 pruebas)

La suite incluye **118 tests unitarios puros en `core`** y **43 tests en `adapter`** (JPA, infraestructura asíncrona/serialización, `MockMvc` y flujo E2E asíncrono con Awaitility).

Con JDK 21 y Maven configurados en tu `PATH`:

```bash
mvn clean test
```

En Windows PowerShell (si tu `JAVA_HOME` global no apunta a JDK 21):

```powershell
$env:JAVA_HOME = "C:\ruta\a\jdk-21"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
mvn clean test
```

---

## Levantar la Aplicación con PostgreSQL 16

1. Crear la base de datos en PostgreSQL 16:

```sql
CREATE DATABASE pending_tasks;
```

2. Configurar variables de entorno (opcional; los valores por defecto se indican en [application.yml](adapter/src/main/resources/application.yml)):

| Variable | Valor por defecto |
| :--- | :--- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/pending_tasks` |
| `DB_USERNAME` | `postgres` |
| `DB_PASSWORD` | `postgres` |
| `SERVER_PORT` | `8080` |

3. Ejecutar el módulo `adapter` (en una base nueva sin esquema previo, podés pasar `ddl-auto=update` en el primer arranque; por defecto utiliza `validate`):

```bash
mvn -pl adapter spring-boot:run -Dspring-boot.run.arguments="--spring.jpa.hibernate.ddl-auto=update"
```

---

## Endpoints REST y Ejemplos de Uso

### 1. Crear Curso — `POST /api/cursos` (`201 Created`)

```bash
curl -i -X POST http://localhost:8080/api/cursos \
  -H "Content-Type: application/json" \
  -d '{
    "codigo": "CUR-001",
    "titulo": "Programación Avanzada I",
    "cupoMaximo": 30,
    "fechaInicio": "2026-03-15",
    "arancel": 15000.00,
    "estado": "EN_CURSO"
  }'
```

*(Si se omite `estado`, el dominio asigna `PUBLICADO` por defecto.)*

### 2. Inscribir Estudiante — `POST /api/cursos/{cursoId}/inscripciones` (`201 Created`)

```bash
curl -i -X POST http://localhost:8080/api/cursos/{cursoId}/inscripciones \
  -H "Content-Type: application/json" \
  -d '{
    "estudianteEmail": "ana.garcia@undec.edu.ar",
    "estudianteNombre": "Ana García",
    "montoAbonado": 15000.00
  }'
```

- Si `montoAbonado == arancel` → la inscripción nace `CONFIRMADA`.
- Si `montoAbonado < arancel` → la inscripción nace `PENDIENTE_PAGO`.
- Rechaza cursos inexistentes (`404`), cursos no inscribibles / duplicados / cupo agotado (`409`) y datos inválidos (`400`).

### 3. Solicitar Cierre de Acta (Asíncrono) — `POST /api/cursos/{cursoId}/cierre-acta` (`202 Accepted`)

```bash
curl -i -X POST http://localhost:8080/api/cursos/{cursoId}/cierre-acta
```

Respuesta inmediata:
- **HTTP `202 Accepted`**
- Header **`Location: /api/tasks/{taskId}`**
- Body:

```json
{
  "taskId": "3f8a6e3d-12c4-4e11-9a51-9a1b2c3d4e5f",
  "status": "PENDING"
}
```

- Rechaza cursos ya `FINALIZADO` (`CursoYaFinalizadoException` → `409`), cursos en `BORRADOR`/`CANCELADO` (`409`), doble encolado con tarea activa (`409`) o curso inexistente (`404`).

### 4. Consultar Estado de Tarea (Polling) — `GET /api/tasks/{taskId}` (`200 OK`)

```bash
curl -i http://localhost:8080/api/tasks/{taskId}
```

Ejemplo de respuesta cuando el worker finaliza (`COMPLETED`):

```json
{
  "taskId": "3f8a6e3d-12c4-4e11-9a51-9a1b2c3d4e5f",
  "tipo": "CIERRE_ACTA_CURSO",
  "referenciaId": "a1b2c3d4-...",
  "status": "COMPLETED",
  "resultadoJson": "{\"cursoId\":\"a1b2c3d4-...\",\"cursoCodigo\":\"CUR-001\",\"alumnosRegulares\":2,\"totalRecaudado\":30000.00}",
  "mensajeError": null,
  "creadoEn": "2026-12-14T14:30:00.123",
  "finalizadoEn": "2026-12-14T14:30:00.285"
}
```

Si ocurre un fallo interno durante el procesamiento, el estado pasa a `FAILED` con el detalle persistido en `mensajeError` y `finalizadoEn` informado.

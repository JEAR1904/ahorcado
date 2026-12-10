# DESICIONS.md — Registro de Decisiones Arquitectónicas y de Contratos (ADR)

> **Principio Rector:** Todas las decisiones de diseño, contratos públicos (`app.dtos.*`), persistencia y manejo de excepciones de este proyecto se toman estrictamente con base en **[`docs/ers.md`](docs/ers.md) como fuente suprema de verdad**. Ante cualquier discrepancia entre borradores previos o código heredado, prevalece lo especificado en [`docs/ers.md`](docs/ers.md).

---

## ADR-01: Alineación Estricta de Contratos `dtos.*` (actualmente `app.dtos.*`) con `docs/ers.md`

* **Fecha:** 2026-12-09
* **Estado:** Aprobada (paquete migrado a `app.dtos.*` en `ADR-08`)
* **Contexto:** Los contratos iniciales introducidos en el PR `#47` presentaban diferencias respecto a `docs/ers.md` y `docs/test.md` (nombres de constantes en `EstadoJuego`, campos de `Puntuacion`, ausencia de `letrasFalladas`/`aciertos`/`puntaje` en `VistaPartida` y nombre del método `top10()`). Dado que el módulo `frontend` aún no importaba `dtos.*`, se congelan las firmas definitivas antes de implementar los casos de uso.
* **Decisiones:**
  1. **`EstadoJuego`:** Se renombran `VICTORIA`/`DERROTA` a **`GANADA`** y **`PERDIDA`**, conservando `EN_CURSO`, en correspondencia exacta con `US-04`, `CP-10` y `CP-11` de `docs/ers.md`.
  2. **`Dificultad`:** Se conservan `FACIL("Fácil", 10)`, `MEDIA("Media", 7)` y `DIFICIL("Difícil", 5)`, añadiendo el multiplicador de puntaje (`1.0`, `1.5`, `2.0`) y `getMultiplicador()` conforme a `docs/ers.md` §3.1 y §3.3.
  3. **`ResultadoIntento`:** Se mantiene `ACIERTO`, `FALLO`, `REPETIDA`, `INVALIDA` y `PARTIDA_TERMINADA` para cubrir `US-03` y los intentos posteriores al fin de partida (`docs/test.md` `CP-11`).
  4. **`VistaPartida`:** Se define como `record` inmutable con copias defensivas (`List.copyOf`) e incorpora `int aciertos` (número de posiciones reveladas en la palabra secreta, iniciando en `0`), `List<Character> letrasFalladas` (descartes separados de `letrasUsadas`) e `int puntaje` (`0` mientras esté `EN_CURSO` o `PERDIDA`; puntaje calculado al alcanzar `GANADA`). El constructor compacto garantiza además que `palabraSecreta` sea siempre `""` mientras `estado == EstadoJuego.EN_CURSO`.
  5. **`Puntuacion`:** Se define como `record` inmutable con el esquema exacto del archivo CSV definido en `docs/ers.md` §3.3 (`nombre,palabra,dificultad,intentosRestantes,puntos`):
     ```java
     public record Puntuacion(
             String nombre,
             String palabra,
             Dificultad dificultad,
             int intentosRestantes,
             int puntos)
     ```
  6. **`ServicioJuego`:**
     * `Puntuacion guardarPuntuacion(String nombre) throws IOException`: retorna el registro `Puntuacion` persistido y conserva la excepción verificada `IOException`.
     * `List<Puntuacion> obtenerTop10() throws IOException`: renombrado desde `top10()` para corresponder con la documentación (`docs/test.md`).
     * `Optional<Long> getSemilla()`: se mantiene `Optional<Long>` junto con `setSemilla(Long)` (`null` para modo aleatorio).

---

## ADR-02: Preferencia por `record` y Clases Inmutables

* **Fecha:** 2026-12-09
* **Estado:** Aprobada
* **Decisión:** Todos los DTOs, objetos de valor y respuestas entre capas deben modelarse preferentemente con `record` de Java 17 o clases inmutables con atributos `private final` y copias defensivas (`List.copyOf`, `Collections.unmodifiableList`), evitando exposición de referencias mutables (`SpotBugs EI_EXPOSE_REP`).

---

## ADR-03: Política de Manejo de Excepciones por Controlador Específico

* **Fecha:** 2026-12-09
* **Estado:** Aprobada
* **Decisión:**
  1. Las entidades de dominio, DTOs y casos de uso **validan estrictamente sus precondiciones** y lanzan excepciones tipadas explícitas sin corromper el estado interno:
     * `IllegalArgumentException`: parámetros nulos, vacíos o fuera de rango (por ejemplo, `setDificultad(null)` en `CP-13`, nombres en blanco o valores numéricos negativos).
     * `IllegalStateException`: operaciones invocadas fuera del ciclo de vida permitido (por ejemplo, intentar una letra o consultar `vistaActual()` sin partida iniciada, o invocar `guardarPuntuacion(...)` cuando la partida no está en `EstadoJuego.GANADA`).
     * `IOException`: fallos reales de lectura/escritura en archivos de texto plano (`palabras.txt` o `puntuaciones.csv`), manteniendo el comportamiento controlado de `CP-23` (archivo inexistente retorna lista vacía sin lanzar excepción).
  2. **Todas las excepciones son manejadas por el controlador/consumidor específico** en la frontera correspondiente, nunca silenciadas ni tragadas silenciosamente en dominio o infraestructura.

---

## ADR-04: Persistencia con Interfaz de Repositorio Único e Inversión de Dependencias (DIP)

* **Fecha:** 2026-12-09
* **Estado:** Aprobada
* **Contexto:** `docs/ers.md` §2.3 prohíbe el uso de bases de datos (SQLite) y exige persistencia en archivos de texto plano UTF-8 dentro de `AHORCADO_DATA_DIR` (respaldo `data/`). Existían clases muertas heredadas (`infrastructure/SqliteUserRepository.java` y `infrastructure/UserRepository.java`).
* **Decisión:**
  1. Se eliminan `SqliteUserRepository.java` y `UserRepository.java`.
  2. Se define una **interfaz única genérica de servicio de repositorio** con las operaciones CRUD básicas en [`servicios.puertos.Repositorio<T, I>`](backend/src/main/java/servicios/puertos/Repositorio.java):
     * `guardar(T entidad)`
     * `buscarPorId(I id)`
     * `listarTodos()`
     * `actualizar(I id, T entidad)`
     * `eliminarPorId(I id)`
  3. **Inversión de Dependencias (DIP):**
     * La capa `dominio.*` permanece 100 % libre de `java.io`.
     * Los orquestadores de casos de uso (`app.casosuso.*`) dependen **exclusivamente** de las abstracciones en `servicios.puertos.*` (`Repositorio<T, I>` y `GeneradorAleatorio`).
     * La capa `infraestructura.*` provee las implementaciones concretas de dichas interfaces (`RepositorioDiccionarioArchivo`, `RepositorioPuntuacionesCsv`, `GeneradorAleatorioSemilla`), inyectadas por constructor para facilitar pruebas unitarias aisladas con `@TempDir`.

---

## ADR-05: Flujo de Integración de Ramas en `main` Local y Publicación vía Fork y PR

* **Fecha:** 2026-12-09
* **Estado:** Aprobada
* **Contexto:** El desarrollo del módulo `backend` se realiza desde un fork (`rem`: `Ceduardome1/MetodosAgiles_Final_Ahorcado`) y se integra al repositorio principal (`JEAR1904/MetodosAgiles_Final_Ahorcado`) mediante Pull Requests desde `Ceduardome1:main` hacia `JEAR1904:main`. Al haberse desarrollado múltiples historias encadenadas (`feature/us-06-dificultad`, `feature/us-02-inicio-partida`, `feature/us-03-letras`) sin fusionarlas previamente en el `main` local, las funcionalidades quedaron aisladas fuera de `main`, generando desfase al intentar publicar cambios hacia el fork y el PR.
* **Decisión:**
  1. **Rama por historia desde `main` local:** Cada historia de usuario (`US-XX`) se implementa en su propia rama `feature/us-XX-nombre` creada a partir de `main` local actualizado, respetando el ciclo TDD (`test:` $\rightarrow$ `feat:`).
  2. **Integración obligatoria al `main` local al concluir cada historia:** Una vez implementada y verificada la rama `feature/us-XX-nombre`, debe fusionarse obligatoriamente en `main` local mediante `git merge --no-ff feature/us-XX-nombre` antes de cerrar la tarea o comenzar la siguiente. Esto preserva el historial de cada rama y mantiene `main` como primer padre (`--first-parent`).
  3. **Prohibición de ramas terminadas huérfanas:** Antes de dar por concluido cualquier ciclo local, se verifica con `git branch --no-merged main` que no quede ninguna rama implementada fuera de `main` local y se ejecuta `mvn -B verify` desde `main`.
  4. **Publicación controlada hacia el Fork y Pull Request:** Se mantiene el candado de seguridad local (sin `git push` ni `gh pr create` automáticos). Cuando el desarrollador revise y apruebe su `main` local (o autorice explícitamente al agente), el orden obligatorio de publicación es:
     1. Subir `main` local al fork: `git push rem main`.
     2. Abrir o actualizar el Pull Request desde `Ceduardome1:main` hacia `JEAR1904:main` vinculando los sub-issues cerrados (`Closes #ID`).

---

## ADR-06: Aislamiento de Prueba SPI en `frontend` tras Registro de `servicios.JuegoAhorcado`

* **Fecha:** 2026-12-09
* **Estado:** Aprobada (excepción puntual autorizada en prueba unitaria de integración SPI; descriptor actualizado a `app.dtos.ServicioJuego` en `ADR-08`)
* **Contexto:** Al integrar las ramas de `backend` (`US-06`, `US-02`, `US-03`) en `main` local, se registró oficialmente el proveedor SPI `servicios.JuegoAhorcado` en [`backend/src/main/resources/META-INF/services/app.dtos.ServicioJuego`](backend/src/main/resources/META-INF/services/app.dtos.ServicioJuego) (originalmente `dtos.ServicioJuego`). Esto provocó el fallo de la prueba [`PantallaDificultadTest.appSinBackendUsaServicioNoDisponible`](frontend/src/test/java/ahorcado/frontend/PantallaDificultadTest.java), que asumía la ausencia temporal del proveedor SPI en el classpath para afirmar `App.cargarServicio() instanceof ServicioNoDisponible`.
* **Decisión:**
  1. **Aislamiento de la prueba de respaldo (`fallback`):** En [`PantallaDificultadTest`](frontend/src/test/java/ahorcado/frontend/PantallaDificultadTest.java), `appSinBackendUsaServicioNoDisponible()` aísla temporalmente el `ContextClassLoader` ocultando `META-INF/services/app.dtos.ServicioJuego` (y restaurándolo en `finally`) para validar genuinamente el respaldo `ServicioNoDisponible` aun con el backend integrado.
  2. **Validación positiva del SPI:** Se agrega `appConBackendCargaServicioSpi()` para verificar que `App.cargarServicio()` descubre una implementación real de `app.dtos.ServicioJuego` (distinta de `ServicioNoDisponible`) cuando el proveedor SPI está registrado.
  3. **Verificación integral en ese hito:** `mvn -B verify` pasó al 100 % en `backend` (47 pruebas) y `frontend` (34 pruebas), cumpliendo JaCoCo ($\ge 70\%$), Checkstyle (`0` violaciones) y SpotBugs (`0` hallazgos).

---

## ADR-07: Refactorización Final de Consolidación de Casos de Uso y Sincronización Documental

* **Fecha:** 2026-12-09
* **Estado:** Aprobada
* **Contexto:** Tras completar los 8 pasos del backlog de `backend` (`US-06`, `US-02`, `US-03`, `US-04`, `US-07`, `US-08`, `US-11`, `US-09`), el crecimiento incremental dejó dos orquestadores adicionales no contemplados en `docs/architecture.md` (`EvaluarFinPartidaUC` y `SeleccionarPalabraUC`), constructores telescópicos acumulados en `JuegoAhorcado`, el repositorio temporal `RepositorioDiccionarioMemoria` en `src/main` (ya reemplazado por `RepositorioDiccionarioArchivo` en `US-07`) y carpetas vacías heredadas en `backend/src/main/java/`.
* **Decisiones:**
  1. **Alineación exacta de los 5 orquestadores (`app.casosuso.*`, originalmente `servicios.casosuso.*`):**
     * Se absorbe `EvaluarFinPartidaUC` dentro de [`ProcesarIntentoLetraUC`](backend/src/main/java/app/casosuso/ProcesarIntentoLetraUC.java), evaluando `evaluarFin()` al registrar aciertos y fallos (`US-03 + US-04 + US-08`).
     * Se absorbe `SeleccionarPalabraUC` dentro de [`IniciarPartidaUC`](backend/src/main/java/app/casosuso/IniciarPartidaUC.java), centralizando el filtrado por dificultad y selección reproducible sobre `Repositorio` y `GeneradorAleatorio` (`US-02 + US-07 + US-11`).
  2. **Limpieza de producción y doble de prueba:**
     * Se traslada `RepositorioDiccionarioMemoria` de `backend/src/main` a [`backend/src/test/java/infraestructura/RepositorioDiccionarioMemoria.java`](backend/src/test/java/infraestructura/RepositorioDiccionarioMemoria.java) como doble de prueba aislado en memoria.
     * Se eliminan los directorios vacíos heredados (`controllers/`, `domain/`, `services/`).
  3. **Simplificación de la fachada SPI [`JuegoAhorcado`](backend/src/main/java/servicios/JuegoAhorcado.java):**
     * Se consolidan los constructores telescópicos en el constructor SPI sin argumentos (`public JuegoAhorcado()`), un constructor paquete-privado respaldado por el `record Dependencias` y factorías mínimas de prueba (`conDiccionario`, `conPuntuaciones`, `conDependencias`, `conEstadoInicial`).
  4. **Componentes adicionales conservados y sincronizados en documentación:**
     * Se documentan explícitamente en [`docs/architecture.md`](docs/architecture.md) y [`docs/ers.md`](docs/ers.md) los componentes introducidos para cumplir DIP, SRP e inmutabilidad: `dominio.EntradaDiccionario`, `dominio.NormalizadorAcentos`, `servicios.puertos.Repositorio`, `servicios.puertos.GeneradorAleatorio` e `infraestructura.GeneradorAleatorioSemilla`.

---

## ADR-08: Reorganización Final de Paquetes (`app.*` en `backend` y Modularización de `frontend`)

* **Fecha:** 2026-12-10
* **Estado:** Aprobada
* **Contexto:** Tras integrarse todas las historias de `frontend` (`US-01` a `US-11`) y la suite de pruebas de aceptación e integración E2E (`IntegracionFrontBackTest`), se realizó una reorganización final de paquetes para agrupar la capa de aplicación del `backend` bajo `app.*` y modularizar la capa de presentación de `frontend` por responsabilidad.
* **Decisiones:**
  1. **Reorganización de paquetes en `backend`:**
     * `dtos.*` $\rightarrow$ **`app.dtos.*`** (`backend/src/main/java/app/dtos/`).
     * `servicios.casosuso.*` $\rightarrow$ **`app.casosuso.*`** (`backend/src/main/java/app/casosuso/`).
     * Descriptor SPI renombrado de `META-INF/services/dtos.ServicioJuego` a **[`META-INF/services/app.dtos.ServicioJuego`](backend/src/main/resources/META-INF/services/app.dtos.ServicioJuego)** (contenido: `servicios.JuegoAhorcado`).
  2. **Reorganización modular de `frontend`:**
     * Punto de entrada `App` trasladado a [`ahorcado.frontend.app.bootstrap.App`](frontend/src/main/java/ahorcado/frontend/app/bootstrap/App.java) (actualizando `<main.class>` en `frontend/pom.xml` y el método `public static ServicioJuego cargarServicio()`).
     * Vistas de consola agrupadas en `views.*` (`PantallaAyuda`, `PantallaConfiguracion`, `PantallaDificultad`, `PantallaPartida`, `PantallaPuntuaciones`).
     * Recursos de presentación y enrutamiento agrupados en `resources.*` (`DibujoAhorcado`, `MensajesPartida`, `MenuPrincipal`, `OpcionMenu`, `ServicioNoDisponible`).
     * Servicio de consola agrupado en `services.Consola`.
  3. **Ajustes de compatibilidad y calidad autorizados:**
     * Eliminación de importaciones con comodín (`AvoidStarImport`) en `ContratosDtoTest` y `MenuPrincipal`.
     * Actualización del filtro de aislamiento SPI en `PantallaDificultadTest` a `META-INF/services/app.dtos.ServicioJuego`.
     * Ampliación de `IntegracionFrontBackTest.ceroAcoplamientoDirecto()` (Criterio 4.1) para prohibir también importaciones de `app.casosuso.*` en `frontend/src/main/java`.
  4. **Verificación integral final:** `mvn -B clean verify` aprueba al 100 % con **`154` pruebas totales** (`92` en `backend` + `62` en `frontend`, incluyendo las `10` pruebas E2E de `IntegracionFrontBackTest`), cobertura JaCoCo **`99.39 %`** en `backend` y **`99.28 %`** en `frontend`, `0` violaciones de Checkstyle, `0` hallazgos de SpotBugs y ejecución verificada del JAR empaquetado (`frontend/target/ahorcado.jar`).

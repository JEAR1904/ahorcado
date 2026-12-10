# Guía de Pruebas, TDD y Aseguramiento de Calidad

> [← Volver al Mapa General del Proyecto (`README.md`)](../README.md) · [Guía de Ejecución](guia-ejecucion.md) · [Guía de Docker y DevOps](guia-docker.md)

Este proyecto aplica **eXtreme Programming (XP)** con **Desarrollo Guiado por Pruebas (TDD)** en ciclos cortos *Rojo → Verde → Refactor*, complementado con pruebas de aceptación e integración *end-to-end*, control de cobertura (**JaCoCo**) y análisis estático automatizado (**Checkstyle** y **SpotBugs**).

Para consultar el detalle funcional de cada caso de prueba (`CP-01` a `CP-27` e `INT-01` a `INT-07`), revisa [`docs/test.md`](test.md) y [`docs/integration_tests.md`](integration_tests.md).

---

## 1. Ejecución Completa de la Suite (Recomendado)

Un único comando Maven desde la raíz ejecuta compilación JDK 17 (`-Xlint:all`), todas las pruebas unitarias de `backend` y `frontend`, las pruebas de integración E2E, la validación de cobertura JaCoCo ($\ge 70\%$), Checkstyle y SpotBugs:

```bash
mvn -B clean verify
```

### Resultado esperado actual

| Módulo | Suite JUnit 5 | Cobertura JaCoCo (Líneas / Ramas) | Checkstyle | SpotBugs |
| :--- | :---: | :---: | :---: | :---: |
| **`backend`** | **92** unitarias (`0` fallos) | **99.39 %** / **95.61 %** | `0` violaciones | `0` hallazgos |
| **`frontend`** | **62** (`52` unitarias + `10` E2E) (`0` fallos) | **99.28 %** / **96.88 %** | `0` violaciones | `0` hallazgos |
| **Total** | **154 pruebas aprobadas** | **> 99 %** (umbral mínimo: `70 %`) | **Aprobado** | **Aprobado** |

---

## 2. Comandos por Nivel de Prueba

### 2.1 Solo pruebas unitarias de `backend` (`CP-04` a `CP-27`)

```bash
mvn -B -pl backend test
```

Incluye las siguientes suites aisladas (con `@TempDir` y el doble en memoria `RepositorioDiccionarioMemoria`):
* `dtos.ContratosDtoTest` — Contratos SPI inmutables (`app.dtos.*`).
* `dominio.ConfiguracionJuegoTest`, `dominio.PalabraOcultaYEstadoPartidaTest`, `dominio.CalculadoraPuntajeTest` — Reglas puras sin `java.io`.
* `servicios.JuegoAhorcadoDificultadTest`, `servicios.IniciarPartidaTest`, `servicios.ProcesarIntentoLetraTest`, `servicios.FinPartidaTest`, `servicios.DiccionarioSeleccionPalabraTest`, `servicios.NormalizacionAcentosTest`, `servicios.SemillaReproducibleTest`, `servicios.GestionarPuntuacionesTest` — Fachada SPI y 5 orquestadores (`app.casosuso.*`).
* `infraestructura.RepositorioDiccionarioArchivoTest`, `infraestructura.RepositorioPuntuacionesCsvTest` — Persistencia UTF-8 y resolución de `AHORCADO_DATA_DIR`.

### 2.2 Solo pruebas de `frontend` (unitarias + aceptación E2E)

> **Nota:** `frontend` depende del artefacto `backend`, por lo que al ejecutarlo de forma selectiva conviene usar `-am` (*also-make*) o haber corrido `mvn install` / `mvn verify` en la raíz.

```bash
mvn -B -pl frontend -am test
```

Incluye:
* **Unitarias (`52` pruebas):** `MenuPrincipalTest`, `PantallaDificultadTest`, `PantallaPartidaTest`, `DibujoAhorcadoTest`, `PantallaConfiguracionTest`, `PantallaPuntuacionesTest`, `PantallaAyudaTest`.
* **Aceptación / Integración E2E (`10` pruebas):** `IntegracionFrontBackTest`.

### 2.3 Solo pruebas de aceptación e integración End-to-End (`INT-01` a `INT-07`)

Arranca el juego real (`ahorcado.frontend.app.bootstrap.App`) en un proceso Java separado mediante `ProcesoJuego`, descubriendo `servicios.JuegoAhorcado` por SPI y operando sobre archivos reales en una carpeta temporal inyectada vía `AHORCADO_DATA_DIR`:

```bash
mvn -B -pl frontend -am verify -Dtest=IntegracionFrontBackTest -Dsurefire.failIfNoSpecifiedTests=false
```

Escenarios cubiertos:
* `INT-01`: Descubrimiento SPI (`servicios.JuegoAhorcado`), menú principal y salida limpia.
* `INT-02`: Partida ganada con semilla `42`, guardado en `puntuaciones.csv` y despliegue en Top 10.
* `INT-03`: Derrota en Difícil (`5` fallos), arte ASCII progresivo y revelación de palabra secreta.
* `INT-04`: Entradas inválidas y letras repetidas sin descontar intentos.
* `INT-05`: Diccionario externo filtrado por dificultad y respaldo automático a `classpath:palabras.txt`.
* `INT-06`: Normalización de acentos `ON`/`OFF` y semilla desde `Configuración`.
* `INT-07`: Persistencia real en `AHORCADO_DATA_DIR` entre reinicios consecutivos del proceso.
* `Criterio 4.1`: Verificación automática de cero acoplamiento directo (`frontend/src/main/java` no importa `dominio.*`, `servicios.*`, `app.casosuso.*` ni `infraestructura.*`).

### 2.4 Ejecutar una clase o un método específico

```bash
# Ejecutar una sola clase de prueba en backend
mvn -B -pl backend test -Dtest=NormalizacionAcentosTest

# Ejecutar un solo método de prueba
mvn -B -pl backend test -Dtest=GestionarPuntuacionesTest#top10OrdenaDescendenteYLimitaADiez
```

---

## 3. Análisis Estático y Reportes de Cobertura

### 3.1 Ejecutar Checkstyle y SpotBugs por separado

```bash
# Estilo de código (4 espacios, llaves {}, <= 120 caracteres/línea, sin import con *)
mvn -B checkstyle:check

# Detección estática de bugs de alta prioridad (esfuerzo Max, umbral High)
mvn -B compile spotbugs:check
```

Las reglas compartidas residen en:
* [`config/checkstyle/checkstyle.xml`](../config/checkstyle/checkstyle.xml) (aplica tanto a `src/main` como a `src/test`).
* [`config/spotbugs/spotbugs-exclude.xml`](../config/spotbugs/spotbugs-exclude.xml).

### 3.2 Ubicación de reportes generados tras `mvn -B clean verify`

| Reporte | Ruta en `backend` | Ruta en `frontend` |
| :--- | :--- | :--- |
| **Cobertura JaCoCo (HTML)** | `backend/target/site/jacoco/index.html` | `frontend/target/site/jacoco/index.html` |
| **Cobertura JaCoCo (CSV)** | `backend/target/site/jacoco/jacoco.csv` | `frontend/target/site/jacoco/jacoco.csv` |
| **Surefire (JUnit 5)** | `backend/target/surefire-reports/` | `frontend/target/surefire-reports/` |
| **Checkstyle (XML)** | `backend/target/checkstyle-result.xml` | `frontend/target/checkstyle-result.xml` |
| **SpotBugs (XML)** | `backend/target/spotbugsXml.xml` | `frontend/target/spotbugsXml.xml` |

# Juego de Consola «Ahorcado» — Java 17 · Scrum + XP + DevOps

[![CI/CD Ahorcado](https://github.com/JEAR1904/ahorcado/actions/workflows/ci-cd.yml/badge.svg)](https://github.com/JEAR1904/ahorcado/actions/workflows/ci-cd.yml)
![Java 17](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-Multim%C3%B3dulo-C71A36?logo=apachemaven&logoColor=white)
![JUnit 5](https://img.shields.io/badge/JUnit%205-154%20pruebas-25A162?logo=junit5&logoColor=white)
![JaCoCo](https://img.shields.io/badge/JaCoCo-99.3%25%20cobertura-brightgreen)
![Docker](https://img.shields.io/badge/Docker-GHCR%20Multietapa-2496ED?logo=docker&logoColor=white)

> **Mapa general del proyecto:** Punto de entrada central para comprender el enfoque académico y ágil (**Scrum + eXtreme Programming + DevOps**), el cumplimiento de la especificación del curso y el acceso directo a todas las guías operativas y documentos técnicos del repositorio.

---

## 1. Enfoque Académico y Objetivo del Proyecto

Este proyecto fue desarrollado en la asignatura **Métodos Ágiles** de la carrera de **Ingeniería en Sistemas Computacionales** del **Instituto Tecnológico de Culiacán (TecNM)**.

Su objetivo principal va más allá de implementar un juego de consola «Ahorcado» en **Java 17**: consiste en **aplicar de forma rigurosa un flujo profesional de ingeniería de software ágil**, combinando:

* **Scrum:** Planificación en **2 iteraciones (Sprints) de 1 semana**, Product Backlog priorizado (MoSCoW) con **11 Historias de Usuario (`US-01` a `US-11`, 26 Story Points, 33 sub-issues)**, criterios de aceptación en formato Gherkin, *Definition of Ready (DoR)* y *Definition of Done (DoD)*.
* **eXtreme Programming (XP):**
  * **TDD (*Test-Driven Development*):** Desarrollo guiado por pruebas en ciclos cortos *Rojo → Verde → Refactor* con **JUnit 5** (commits `test:` previos a `feat:`).
  * **Refactorización continua y diseño limpio:** Arquitectura desacoplada por **SPI (`java.util.ServiceLoader`)**, inmutabilidad (`record` de Java 17), inversión de dependencias (**DIP**) y consolidación de casos de uso (`ADR-07`, `ADR-08`).
  * **Propiedad colectiva y revisión por pares:** Ramas aisladas (`feature/*`), *Conventional Commits* y Pull Requests revisados con trazabilidad de issues (`Closes #ID`).
* **DevOps (CI/CD y Contenerización):**
  * **Integración Continua (CI):** Pipeline en [`.github/workflows/ci-cd.yml`](.github/workflows/ci-cd.yml) que ejecuta compilación en JDK 17, **154 pruebas automatizadas** (unitarias + aceptación E2E), verificación de cobertura **JaCoCo ($\ge 70\%$)** y análisis estático con **Checkstyle** y **SpotBugs**.
  * **Entrega Continua (CD) con Docker:** Empaquetado de *fat-JAR* (`ahorcado.jar`), construcción de imagen **Docker multietapa** ligera (JRE 17 Alpine, usuario no root, volumen `/app/data`), prueba de humo automatizada y publicación en **GitHub Container Registry (`ghcr.io/jear1904/ahorcado`)**.

### Equipo de Desarrollo — Equipo 2 (ITC)

| Integrante | GitHub | Rol Principal en el Proyecto |
| :--- | :---: | :--- |
| **José Ernesto Ayala Rodríguez** | `@JEAR1904` | Capa de Presentación (`frontend`), CI/CD, Docker y Pruebas de Integración E2E |
| **César Eduardo Meza Escobar** | `@Ceduardome1` | Capa de Negocio e Infraestructura (`backend`), Arquitectura Limpia y Persistencia |

---

## 2. Cumplimiento de la Especificación del Curso

El proyecto satisface íntegramente los requisitos funcionales, no funcionales, entregables y rúbrica establecidos en el material académico **[`docs/Especificacion_Ahorcado_Java_Scrum_XP.pdf`](docs/Especificacion_Ahorcado_Java_Scrum_XP.pdf)**:

| Criterio de Evaluación (Rúbrica PDF §16) | Peso | Evidencia de Cumplimiento en el Repositorio |
| :--- | :---: | :--- |
| **Backlog y criterios de aceptación bien definidos** | 20 % | 11 historias (`US-01` a `US-11`, 26 SP) con Gherkin, 33 sub-issues, DoR/DoD y matriz de **27 casos de aceptación** (`CP-01` a `CP-27`) en [`docs/ers.md`](docs/ers.md) y [`docs/plan.md`](docs/plan.md). |
| **Aplicación de TDD / Pruebas ($\ge 70\%$ cobertura)** | 25 % | **154 pruebas JUnit 5 aprobadas** (`92` backend + `52` unitarias frontend + `10` E2E en `IntegracionFrontBackTest`). Cobertura JaCoCo: **99.39 %** en `backend` y **99.28 %** en `frontend`. |
| **Flujo Git y PRs con revisión** | 15 % | Ramas `feature/*`, *Conventional Commits*, Pull Requests con revisión por pares, integración limpia en `main` y registro en [`DESICIONS.md`](DESICIONS.md) (`ADR-05`). |
| **CI/CD funcional (build y análisis estático)** | 20 % | Workflow [`.github/workflows/ci-cd.yml`](.github/workflows/ci-cd.yml) con `mvn -B verify`, **0 violaciones Checkstyle**, **0 hallazgos SpotBugs**, artefactos (`reportes`, `ahorcado-jar`), build **Docker** y publicación en **GHCR** con prueba de humo. |
| **Funcionalidad y calidad del código** | 20 % | Todas las funcionalidades implementadas: menú de 6 opciones, 3 dificultades (`10/7/5`), dibujo ASCII progresivo, diccionario externo `palabras.txt` con respaldo embebido, normalización de acentos (`Á` ≡ `A`, `Ñ != N`), semilla reproducible, Top 10 en `puntuaciones.csv` (sin BD) y pantalla de ayuda. |

---

## 3. Índice General de Documentación y Guías

Toda la documentación está organizada por propósito en archivos Markdown independientes:

### Guías Operativas (Ejecución, Pruebas y Docker)

| Documento | Descripción |
| :--- | :--- |
| **[`docs/guia-ejecucion.md`](docs/guia-ejecucion.md)** | Guía paso a paso para compilar el *fat-JAR* (`ahorcado.jar`), ejecutar localmente en Linux/macOS/Windows, configurar `AHORCADO_DATA_DIR`, formato de `palabras.txt`/`puntuaciones.csv` y **ejemplo completo de partida**. |
| **[`docs/guia-pruebas.md`](docs/guia-pruebas.md)** | Guía para ejecutar la suite completa (`mvn -B clean verify`), pruebas por módulo o clase, suite E2E (`IntegracionFrontBackTest`), Checkstyle, SpotBugs y reportes HTML de JaCoCo. |
| **[`docs/guia-docker.md`](docs/guia-docker.md)** | Guía detallada de construcción y ejecución de contenedores Docker, montaje de volúmenes persistentes (`/app/data`), uso de la imagen en GHCR, prueba de humo y detalle del pipeline DevOps CI/CD. |

### Documentación de Ingeniería, Arquitectura y Gestión Ágil

| Documento | Descripción |
| :--- | :--- |
| **[`docs/Especificacion_Ahorcado_Java_Scrum_XP.pdf`](docs/Especificacion_Ahorcado_Java_Scrum_XP.pdf)** | Material académico oficial del curso con visión, requisitos, Product Backlog, DoR/DoD, entregables y rúbrica de evaluación. |
| **[`docs/ers.md`](docs/ers.md)** | Especificación de Requerimientos de Software (fuente técnica de verdad): contratos SPI (`app.dtos.*`), reglas de negocio, fórmula matemática de puntaje y matriz `CP-01` a `CP-27`. |
| **[`docs/architecture.md`](docs/architecture.md)** | Arquitectura Limpia del sistema: desacoplamiento por SPI (`ServiceLoader`), 5 orquestadores de casos de uso (`app.casosuso.*`), puertos DIP (`servicios.puertos.*`) y estructura modular de `backend` y `frontend`. |
| **[`docs/plan.md`](docs/plan.md)** | Planificación de los 2 Sprints, checklist completo por capa, tabla maestra de 33 sub-issues y reglas de flujo Git/PR. |
| **[`docs/test.md`](docs/test.md)** | Especificación detallada de pruebas TDD por historia (`CP-04` a `CP-27`), aislamiento con `@TempDir` y umbrales CI/CD. |
| **[`docs/integration_tests.md`](docs/integration_tests.md)** | Especificación de las pruebas de integración End-to-End (`INT-01` a `INT-07` y verificación automática de cero acoplamiento directo). |
| **[`DESICIONS.md`](DESICIONS.md)** | Registro de Decisiones Arquitectónicas (`ADR-01` a `ADR-08`) con la trazabilidad evolutiva del diseño y refactorizaciones. |

---

## 4. Mapa de Estructura del Repositorio

```text
.
├── pom.xml                                  # POM padre: Java 17, JUnit 5, JaCoCo (>=70%), Checkstyle, SpotBugs
├── Dockerfile                               # Imagen multietapa (Maven/JDK 17 -> JRE 17 Alpine, no-root, /app/data)
├── README.md                                # Mapa general del proyecto e índice global (este archivo)
├── DESICIONS.md                             # Registro de Decisiones Arquitectónicas (ADR-01 a ADR-08)
├── .github/workflows/ci-cd.yml              # Pipeline DevOps: build-test + Docker build/push GHCR + smoke test
├── config/
│   ├── checkstyle/checkstyle.xml            # Reglas Checkstyle (4 espacios, {}, <=120 cols, sin import *)
│   └── spotbugs/spotbugs-exclude.xml        # Filtros SpotBugs (esfuerzo Max, umbral High)
├── backend/                                 # Capa de Negocio e Infraestructura (92 pruebas, 99.39% cobertura)
│   └── src/main/
│       ├── java/app/dtos/                   # Contratos SPI compartidos (ServicioJuego, VistaPartida, Puntuacion...)
│       ├── java/app/casosuso/               # 5 Orquestadores de Casos de Uso (*UC)
│       ├── java/dominio/                    # Entidades puras e inmutables sin java.io
│       ├── java/servicios/                  # Fachada SPI (JuegoAhorcado) y puertos DIP (servicios.puertos.*)
│       ├── java/infraestructura/            # Adaptadores de archivos UTF-8 y generador aleatorio con semilla
│       └── resources/
│           ├── META-INF/services/app.dtos.ServicioJuego
│           └── palabras.txt                 # Diccionario embebido de respaldo
├── frontend/                                # Capa de Presentación CLI (62 pruebas incl. 10 E2E, 99.28% cobertura)
│   └── src/main/java/
│       ├── ahorcado/frontend/app/bootstrap/ # Punto de entrada App (Main-Class + ServiceLoader SPI)
│       ├── resources/                       # MenuPrincipal, OpcionMenu, DibujoAhorcado, MensajesPartida, fallback
│       ├── services/                        # Consola UTF-8
│       └── views/                           # PantallaPartida, Dificultad, Puntuaciones, Configuracion, Ayuda
└── docs/                                    # Especificación PDF, ERS, Arquitectura, Plan, Pruebas y Guías
```

---

## 5. Inicio Rápido (Quick Start)

```bash
# 1. Compilar, ejecutar las 154 pruebas (unitarias + E2E) y validar JaCoCo/Checkstyle/SpotBugs
mvn -B clean verify

# 2. Jugar localmente con el fat-JAR empaquetado (detalle en docs/guia-ejecucion.md)
java -Dfile.encoding=UTF-8 -jar frontend/target/ahorcado.jar

# 3. O ejecutar directamente en Docker (detalle en docs/guia-docker.md)
docker build -t ahorcado:local .
docker run -it --rm ahorcado:local
```

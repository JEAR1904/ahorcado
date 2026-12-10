# TEST.md — Especificación de Pruebas TDD, Calidad y Cobertura

Este documento detalla la estrategia de verificación automatizada para la **Capa de Negocio e Infraestructura (`backend/`)** bajo **JUnit 5**, **JaCoCo**, **Checkstyle** y **SpotBugs**, así como el resumen de calidad integral del proyecto (`backend` + `frontend` + integración E2E).

---

## 1. Principios de Pruebas (TDD y Aislamiento)

1. **Ciclo Rojo $\rightarrow$ Verde $\rightarrow$ Refactor:**
   * Toda prueba unitaria nace antes que la implementación de producción (`commit test:`).
   * Las pruebas validan tanto el comportamiento observable a través de la fachada SPI `servicios.JuegoAhorcado` (`app.dtos.ServicioJuego`) como las reglas internas de los orquestadores (`app.casosuso.*`), entidades puras (`dominio.*`), contratos (`app.dtos.*`) y adaptadores (`infraestructura.*`).
2. **Aislamiento de Sistema de Archivos (`@TempDir` y Doble en Memoria):**
   * Ninguna prueba depende de rutas absolutas locales ni ensucia la carpeta `data/` del repositorio.
   * Para pruebas unitarias de lógica de juego (`US-02`, `US-03`, `US-04`, `US-08`), se utiliza el doble de prueba en memoria `infraestructura.RepositorioDiccionarioMemoria` (ubicado exclusivamente en `backend/src/test/java/`).
   * Para `US-07` (`palabras.txt`), `US-11` (semilla con archivo) y `US-09` (`puntuaciones.csv`), se inyectan directorios temporales mediante `@TempDir Path tempDir` de JUnit 5 y `DirectorioDatosResolver`.
3. **Verificación del Contrato SPI (`ServiceLoader`):**
   * Las suites de `US-06` y `US-02` cargan `ServiceLoader.load(ServicioJuego.class)` y verifican que descubre exactamente una instancia de `servicios.JuegoAhorcado` sin requerir dependencias externas.

---

## 2. Especificación Detallada de Suites de Prueba por Historia (Backend)

### Suite 0 — Contratos Públicos SPI (`app.dtos.*`)
* **Clase implementada:** `dtos.ContratosDtoTest`
* Valida valores y multiplicadores de `Dificultad`, constantes de `EstadoJuego` y `ResultadoIntento`, invariantes e inmutabilidad de `VistaPartida` (incluido ocultamiento de `palabraSecreta` en `EN_CURSO`) y `Puntuacion`.

### Suite 1 — `US-06`: Niveles de Dificultad (`#26`)
* **Clases implementadas:** `servicios.JuegoAhorcadoDificultadTest`, `dominio.ConfiguracionJuegoTest`
* **`CP-12` (Configuración de intentos por nivel):**
  * Verificar que al instanciar `JuegoAhorcado`, la dificultad por defecto sea `Dificultad.MEDIA` (`7` intentos).
  * Seleccionar `Dificultad.FACIL` $\rightarrow$ iniciar partida $\rightarrow$ verificar `intentosRestantes == 10` y `intentosMaximos == 10`.
  * Seleccionar `Dificultad.MEDIA` $\rightarrow$ iniciar partida $\rightarrow$ verificar `intentosRestantes == 7` y `intentosMaximos == 7`.
  * Seleccionar `Dificultad.DIFICIL` $\rightarrow$ iniciar partida $\rightarrow$ verificar `intentosRestantes == 5` y `intentosMaximos == 5`.
* **`CP-13` (Validación de dificultad nula/inválida):**
  * Invocar cambio de dificultad con `null` y verificar que lanza `IllegalArgumentException` conservando intacta la dificultad vigente.

### Suite 2 — `US-02`: Inicio de Partida y Enmascaramiento (`#17`)
* **Clases implementadas:** `servicios.IniciarPartidaTest`, `dominio.PalabraOcultaYEstadoPartidaTest`
* **`CP-04` (Enmascaramiento inicial y ocultamiento de palabra secreta):**
  * Iniciar partida con palabra conocida `"JAVA"`.
  * Verificar que la máscara/progreso contenga 4 guiones bajos (`_ _ _ _`), `aciertos == 0`, `letrasUsadas` vacía, `estado == EstadoJuego.EN_CURSO` y `VistaPartida.palabraSecreta` vacía (`""`).
* **`CP-05` (Reinicio limpio entre partidas):**
  * Jugar una partida parcial (fallar y acertar letras) e iniciar una segunda partida.
  * Verificar que se limpian las letras usadas/descartadas, se restablecen los intentos al máximo de la dificultad vigente, `estado == EstadoJuego.EN_CURSO` y se genera la nueva máscara.
* **Prueba SPI:** Verificar descubrimiento mediante `ServiceLoader.load(ServicioJuego.class)`.

### Suite 3 — `US-03`: Validación de Letras y Progreso (`#20`)
* **Clases implementadas:** `servicios.ProcesarIntentoLetraTest`, `dominio.PalabraOcultaYEstadoPartidaTest`
* **`CP-06` (Acierto con múltiples ocurrencias e insensibilidad a mayúsculas/minúsculas):**
  * Palabra `"CASA"`, ingresar `'a'` (minúscula) $\rightarrow$ retorna `ResultadoIntento.ACIERTO`, revela `_ A _ A`, incrementa aciertos y mantiene intactos los intentos restantes.
* **`CP-07` (Fallo de letra válida):**
  * Palabra `"CASA"`, ingresar `'Z'` $\rightarrow$ retorna `ResultadoIntento.FALLO`, mantiene `_ _ _ _`, decrementa en `1` los intentos restantes y registra `'Z'` en letras usadas/descartadas.
* **`CP-08` (Letra repetida sin penalización):**
  * Ingresar `'A'` dos veces consecutivas (o `'Z'` dos veces) $\rightarrow$ la segunda llamada retorna `ResultadoIntento.REPETIDA` y **no** decrementa intentos.
* **`CP-09` (Entradas inválidas no alfabéticas):**
  * Probar `'7'`, `'@'`, `"AB"`, `" "` y `""` (o `null`) $\rightarrow$ retorna `ResultadoIntento.INVALIDA` y **no** decrementa intentos ni altera el progreso.

### Suite 4 — `US-04`: Detección de Victoria o Derrota (`#23`)
* **Clases implementadas:** `servicios.FinPartidaTest`, `dominio.CalculadoraPuntajeTest`
* **`CP-10` (Victoria al descubrir última letra):**
  * Palabra `"SOL"`, acertar `'S'`, `'O'`, `'L'` con intentos $\ge 1$ $\rightarrow$ `EstadoJuego == EstadoJuego.GANADA`, `VistaPartida.palabraSecreta` revela `"SOL"` y se habilita el puntaje calculado.
* **`CP-11` (Derrota al agotar intentos):**
  * Palabra `"SOL"`, fallar letras distintas hasta reducir `intentosRestantes` a `0` $\rightarrow$ `EstadoJuego == EstadoJuego.PERDIDA` y `VistaPartida.palabraSecreta` revela `"SOL"`.
  * Verificar también que intentar ingresar letras cuando la partida ya está `GANADA` o `PERDIDA` retorna `ResultadoIntento.PARTIDA_TERMINADA` y no altera el resultado final.

### Suite 5 — `US-07`: Carga y Filtrado de Diccionario (`#32`)
* **Clases implementadas:** `infraestructura.RepositorioDiccionarioArchivoTest`, `servicios.DiccionarioSeleccionPalabraTest`
* **`CP-16` (Parseo limpio con comentarios y líneas vacías):**
  * Crear archivo temporal `palabras.txt` con líneas válidas (`FACIL;CASA`, `DIFICIL;ALGORITMO`), líneas en blanco, espacios alrededor de `;` y comentarios `# encabezado`. Verificar que carga únicamente las entradas válidas sin lanzar excepciones.
* **`CP-17` (Filtrado estricto por dificultad):**
  * Iniciar múltiples partidas en `FACIL` vs `DIFICIL` y confirmar que cada palabra seleccionada pertenece exclusivamente al subconjunto etiquetado con esa dificultad.
* **`CP-18` (Respaldo automático a `classpath:palabras.txt`):**
  * Apuntar `AHORCADO_DATA_DIR` a un directorio temporal vacío (sin `palabras.txt`) y verificar que carga sin error el diccionario embebido en `src/main/resources/palabras.txt`.

### Suite 6 — `US-08`: Normalización Configurable de Acentos (`#35`)
* **Clase implementada:** `servicios.NormalizacionAcentosTest`
* **`CP-19` (Normalización activada):**
  * Activar normalización de acentos, iniciar partida con `"ÁRBOL"`, ingresar `'A'` $\rightarrow$ retorna `ACIERTO` y revela `Á _ _ _ _` (conservando la tilde original en la visualización). Probar también ingresar `'Á'` cuando la palabra tiene `'A'`, y verificar que `'Ñ'` no equivale a `'N'`.
* **`CP-20` (Normalización desactivada):**
  * Desactivar normalización de acentos, iniciar partida con `"ÁRBOL"`, ingresar `'A'` $\rightarrow$ retorna `FALLO` y resta `1` intento.

### Suite 7 — `US-11`: Semilla Configurable para Reproducibilidad (`#44`)
* **Clase implementada:** `servicios.SemillaReproducibleTest`
* **`CP-26` (Determinismo con semilla fija):**
  * Configurar semilla `42L`, iniciar partida y revelar palabra al finalizar; volver a configurar semilla `42L` e iniciar nueva partida con la misma dificultad y diccionario $\rightarrow$ ambas partidas seleccionan exactamente la misma palabra y secuencia.
* **`CP-27` (Modo aleatorio con semilla `null`):**
  * Configurar semilla `null` y verificar que el servicio inicia partidas normalmente sin fijar secuencia determinista ni lanzar errores.

### Suite 8 — `US-09`: Cálculo de Puntaje y Ranking Top 10 en CSV (`#38`)
* **Clases implementadas:** `servicios.GestionarPuntuacionesTest`, `infraestructura.RepositorioPuntuacionesCsvTest`
* **`CP-21` (Cálculo exacto de fórmula y escritura CSV):**
  * Ganar una partida en `MEDIA` con palabra de `4` letras y `5` intentos restantes $\rightarrow$ verificar $\text{Puntos} = \text{Math.round}((5 \times 100 + 4 \times 20) \times 1.5) = 870$.
  * Guardar puntuación con nombre `"Jugador, Uno"` $\rightarrow$ verificar que `puntuaciones.csv` contiene el encabezado `nombre,palabra,dificultad,intentosRestantes,puntos` y la fila sanitizada (`Jugador  Uno,...,870`).
* **`CP-22` (Ordenamiento descendente y límite Top 10):**
  * Poblar `puntuaciones.csv` con `12` registros de distintos puntajes (incluyendo un empate en puntos con distinto número de intentos restantes) $\rightarrow$ verificar que `obtenerTop10()` retorna exactamente `10` elementos ordenados de mayor a menor puntaje (y mayor `intentosRestantes` en empate).
* **`CP-23` (Consulta Top 10 sin archivo previo):**
  * Consultar Top 10 apuntando a un `@TempDir` vacío donde no existe `puntuaciones.csv` $\rightarrow$ retorna lista vacía (`List.of()`) sin lanzar excepciones.

---

## 3. Comandos de Ejecución y Umbrales CI/CD

Desde la raíz del proyecto, el pipeline y la verificación local ejecutan:

```bash
# Compilación, pruebas JUnit 5 (unitarias + aceptación E2E), Checkstyle, SpotBugs y reporte JaCoCo
mvn -B clean verify
```

| Herramienta | Criterio de Aprobación Obligatorio | Estado Actual (`backend`) | Estado Actual (`frontend` + E2E) |
| :--- | :--- | :--- | :--- |
| **JDK / Compiler** | Compilación limpia bajo **JDK 17**. | Aprobado (`-Xlint:all`) | Aprobado (`-Xlint:all`) |
| **JUnit 5 (Surefire)** | `0` fallos y `0` errores en todos los módulos. | `92` pruebas aprobadas (`0` fallos) | `62` pruebas aprobadas (`52` unitarias + `10` E2E en `IntegracionFrontBackTest`) |
| **JaCoCo** | Cobertura de líneas **$\ge 70\%$** por módulo. | `99.39 %` líneas (`95.61 %` ramas) | `99.28 %` líneas (`96.88 %` ramas) |
| **Checkstyle** | `0` violaciones (`config/checkstyle/checkstyle.xml`: 4 espacios, `{}` obligatorias, $\le 120$ caracteres/línea, sin `import *`). | `0` violaciones | `0` violaciones |
| **SpotBugs** | `0` bugs detectados (`config/spotbugs/spotbugs-exclude.xml`). | `0` hallazgos | `0` hallazgos |

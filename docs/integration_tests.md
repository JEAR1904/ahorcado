# INTEGRATION.md — Especificación de Pruebas de Integración End-to-End (Frontend ↔ Backend)

**Proyecto:** Juego de Consola «Ahorcado» en Java (`Scrum + XP`)  
**Alcance:** Verificación del ensamblaje SPI (`ServiceLoader`), flujos completos de consola y persistencia real en sistema de archivos (`AHORCADO_DATA_DIR`).

---

## 1. Objetivo de la Suite de Integración

Validar que las dos capas desacopladas del sistema —**Capa de Presentación (`frontend`)** y **Capa de Negocio e Infraestructura (`backend`)**— se descubren dinámicamente mediante `java.util.ServiceLoader` sobre `app.dtos.ServicioJuego` y ejecutan sin errores todos los flujos funcionales de extremo a extremo (`US-01` a `US-11`), sin depender de implementaciones simuladas (`FakeServicioJuego`).

---

## 2. Arquitectura del Banco de Pruebas de Integración

1. **Desacoplamiento de Módulos (Nivel Reactor Maven):**
   * En el `pom.xml` raíz, `frontend` compila exclusivamente contra `app.dtos.*` (`backend`).
   * Durante las pruebas de integración de sistema (o en un perfil/paquete de integración tras empaquetar ambos módulos), se verifica que `ServiceLoader.load(ServicioJuego.class)` resuelva la implementación real `servicios.JuegoAhorcado` registrada en `META-INF/services/app.dtos.ServicioJuego` (evitando caer en el fallback `resources.ServicioNoDisponible`).
2. **Simulación de Consola Interactiva (`System.in` / `System.out`):**
   * Redirección controlada de `InputStream` (secuencia de opciones de menú y letras) y captura de `ByteArrayOutputStream` para validar la salida real renderizada por `ahorcado.frontend.app.bootstrap.App`, `resources.MenuPrincipal`, `views.PantallaPartida`, `views.PantallaDificultad`, `views.PantallaConfiguracion` y `views.PantallaPuntuaciones` conectadas a `servicios.JuegoAhorcado`.
3. **Aislamiento de Persistencia (`Files.createTempDirectory` + `AHORCADO_DATA_DIR`):**
   * Cada escenario de integración utiliza directorios temporales aislados con archivos reales `palabras.txt` y `puntuaciones.csv` para garantizar pruebas deterministas y repetibles.

---

## 3. Escenarios de Prueba de Integración (`INT-01` a `INT-07`)

| ID | Flujo Integrado | Historias Cubiertas | Entrada Simulada (Consola + Archivos) | Resultado Esperado de Extremo a Extremo |
| :---: | :--- | :---: | :--- | :--- |
| **`INT-01`** | **Descubrimiento SPI y arranque de aplicación** | `US-01`, `US-02` | Ejecutar `App` sin mocks con `backend` en el classpath y seleccionar `6` (`Salir`). | `ServiceLoader` instancia `servicios.JuegoAhorcado` (no muestra `ServicioNoDisponible`), imprime las 6 opciones del menú y finaliza limpiamente. |
| **`INT-02`** | **Flujo completo de partida ganada + Top 10 CSV** | `US-01`, `US-02`, `US-03`, `US-04`, `US-09` | Configurar semilla `42L`, seleccionar `Nueva partida`, ingresar las letras ganadoras de la palabra esperada, confirmar guardado con alias `"César"` y abrir `3. Puntuaciones`. | El backend calcula los puntos, escribe la fila en `puntuaciones.csv` y `PantallaPuntuaciones` despliega la tabla con el registro recién guardado en el Top 10. |
| **`INT-03`** | **Flujo completo de derrota + Arte ASCII progresivo** | `US-03`, `US-04`, `US-05`, `US-06` | Seleccionar dificultad `Difícil` (`5` intentos), iniciar partida e ingresar `5` letras erróneas consecutivas. | `DibujoAhorcado` renderiza las 5 etapas progresivas del cadalso hasta la figura completa; al llegar a `0` intentos, `MensajesPartida` anuncia derrota y revela `VistaPartida.palabraSecreta`. |
| **`INT-04`** | **Validación de entradas repetidas e inválidas en vivo** | `US-03` | Durante una partida activa, enviar `'7'`, `"AB"`, `""`, una letra errónea `'Z'` y luego repetir `'Z'`. | `PantallaPartida` traduce los enums `INVALIDA` y `REPETIDA` a avisos en consola sin decrementar los intentos restantes. |
| **`INT-05`** | **Carga de diccionario externo y respaldo** | `US-06`, `US-07` | Apuntar directorio de datos a carpeta con `palabras.txt` personalizado (`FACIL;SOL`, `DIFICIL;ALGORITMO`) y probar también con carpeta vacía. | En `FACIL` selecciona únicamente palabras de esa categoría; si falta el archivo externo, recurre sin fallos al `palabras.txt` embebido en `resources`. |
| **`INT-06`** | **Configuración de acentos y semilla desde menú** | `US-08`, `US-11` | Entrar a `5. Configuración`, activar normalización de acentos (`ON`) y fijar semilla `42L`; jugar una palabra con tilde (ej. `"ÁRBOL"`) ingresando vocal plana `'a'`. | `PantallaConfiguracion` actualiza el estado en `JuegoAhorcado`; el backend valida `'a'` como `ACIERTO` y el frontend muestra `Á` revelada en la máscara. |
| **`INT-07`** | **Simulación de entorno Docker (`AHORCADO_DATA_DIR`)** | `US-07`, `US-09` | Ejecutar el JAR ensamblado (o contenedor Docker) con `AHORCADO_DATA_DIR=/app/data` montado en volumen. | Lee `palabras.txt` desde `/app/data` y persiste `puntuaciones.csv` en el volumen externo conservando los récords entre reinicios. |

---

## 4. Criterios de Aceptación de Integración

1. **Cero acoplamiento directo:** Ninguna clase de `frontend/src/main` importa paquetes `dominio.*`, `servicios.*`, `app.casosuso.*` o `infraestructura.*`; toda comunicación ocurre exclusivamente mediante `app.dtos.*`.
2. **Coexistencia con suites unitarias:** La ejecución de `mvn -B clean verify` mantiene al 100 % en verde las suites unitarias de `backend` (`92` pruebas, `CP-04` a `CP-27`) y `frontend` (`52` pruebas unitarias `CP-01` a `CP-03`, `CP-14`, `CP-15`, `CP-24`, `CP-25`), sumando las `10` pruebas de integración `INT-01` a `INT-07` y Criterio 4.1 (`154` pruebas totales) con cobertura JaCoCo $\ge 70\%$ (`99.39 %` en `backend` y `99.28 %` en `frontend`).

---

## 5. Implementación y Ejecución

Las pruebas de integración están en el módulo `frontend`, que en el `pom.xml` depende de `backend`, así que en las pruebas están disponibles la implementación real `servicios.JuegoAhorcado` y su registro en `META-INF/services/app.dtos.ServicioJuego`.

* **`frontend/src/test/java/ahorcado/frontend/IntegracionFrontBackTest.java`:** escenarios `INT-01` a `INT-07` y el criterio 4.1.
* **`frontend/src/test/java/ahorcado/frontend/ProcesoJuego.java`:** arranca `ahorcado.frontend.app.bootstrap.App` en un **proceso Java separado** (igual que en producción), con la variable de entorno `AHORCADO_DATA_DIR` apuntando a una carpeta temporal propia de cada prueba. Le escribe las opciones y letras por la entrada estándar y captura todo lo que imprime la consola.

Se usa un proceso separado porque el backend lee `AHORCADO_DATA_DIR` con `System.getenv`, y una prueba no puede cambiar las variables de entorno de su propio proceso. Así cada escenario usa archivos reales (`palabras.txt` y `puntuaciones.csv`) sin tocar la carpeta `data/` del repositorio.

| ID | Método de prueba | Qué verifica |
| :---: | :--- | :--- |
| `INT-01` | `int01DescubrimientoSpiYArranque` | `App.cargarServicio()` devuelve `servicios.JuegoAhorcado`; el juego real muestra las 6 opciones, consulta la dificultad al backend (Media, 7 intentos), nunca muestra el aviso de `ServicioNoDisponible` y termina con código `0`. |
| `INT-02` | `int02PartidaGanadaYTop10` | Semilla `42` desde Configuración, partida ganada (`SOL`), guardado con alias `César`, tabla Top 10 con el registro y fila escrita en `puntuaciones.csv`. |
| `INT-03` | `int03DerrotaConDibujoProgresivo` | Dificultad Difícil, 5 fallos: aparecen en orden las 6 etapas del dibujo ASCII (0 a 5 fallos), `Intentos: 0 / 5`, mensaje de derrota con `ALGORITMO` y sin oferta de guardar. |
| `INT-04` | `int04EntradasInvalidasYRepetidas` | `7`, `AB` y vacío generan 3 avisos de entrada inválida; `Z` resta un intento; repetir `Z` avisa y no resta. |
| `INT-05` | `int05DiccionarioExterno` | Con `palabras.txt` externo (comentarios, líneas vacías y líneas con espacios), en Fácil se juega solo con `SOL`. |
| `INT-05` | `int05RespaldoDiccionarioEmbebido` | Sin `palabras.txt` en la carpeta de datos, la palabra jugada pertenece a las palabras `FACIL` del `palabras.txt` embebido. |
| `INT-06` | `int06AcentosActivadosYSemilla` | Desde Configuración se desactiva y reactiva la normalización y se fija la semilla `42`; en `ÁRBOL`, `a` es acierto y se muestra `Á _ _ _ _`. |
| `INT-06` | `int06AcentosDesactivados` | Con la normalización desactivada, `a` en `ÁRBOL` es fallo y resta un intento. |
| `INT-07` | `int07DirectorioDeDatosPersistente` | Con la misma carpeta de datos en dos ejecuciones (dos arranques del juego): la primera lee el `palabras.txt` de la carpeta y guarda el récord; la segunda muestra ese récord en el Top 10. |
| Criterio 4.1 | `ceroAcoplamientoDirecto` | Ningún archivo de `frontend/src/main/java` importa `dominio.*`, `servicios.*`, `app.casosuso.*` ni `infraestructura.*`. |

**Ejecución:** las pruebas corren con el resto de la suite en `mvn -B clean verify` (localmente y en el pipeline de GitHub Actions). Para correr solo las de integración:

```bash
mvn -B -pl frontend -am verify -Dtest=IntegracionFrontBackTest -Dsurefire.failIfNoSpecifiedTests=false
```

**Nota sobre `INT-07` y Docker:** la prueba automatizada valida el comportamiento de `AHORCADO_DATA_DIR` como volumen ejecutando el juego en procesos separados. La ejecución dentro del contenedor (`docker run -it --rm -v <carpeta>:/app/data <imagen>`) se valida en el paso de prueba de humo del pipeline y en la corrida en el simulador de producción.

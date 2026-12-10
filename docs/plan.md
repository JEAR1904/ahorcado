# INSTITUTO TECNOLÓGICO DE CULIACÁN

## INGENIERÍA EN SISTEMAS COMPUTACIONALES — MÉTODOS ÁGILES

**Proyecto:** Juego de Consola «Ahorcado» en Java (Scrum \+ XP)  
**Maestra:** María del Rosario González Álvarez

* **Ayala Rodríguez José Ernesto (`JEAR1904`)** — Responsable de **Capa Frontend (Pantallas de Consola)**  
* **Meza Escobar César Eduardo (`Ceduardome1`)** — Responsable de **Capa Backend — Lógica de Negocio y Persistencia**

**Repositorio:** `https://github.com/Ceduardome1/MetodosAgiles_Final_Ahorcado`  
**Fecha de actualización:** 10 de diciembre de 2026

---

## 0\. Checklist de Ejecución por Capa y Orden de Dependencia

La ejecución técnica del proyecto se divide por capas arquitectónicas desacopladas mediante el patrón SPI (`java.util.ServiceLoader` sobre la interfaz `app.dtos.ServicioJuego`):

* **José Ernesto Ayala Rodríguez (`JEAR1904`)** asume íntegramente la **Capa Frontend (Pantallas de Consola)**, integrada en **6 Pull Requests** más la suite de pruebas de integración E2E (`IntegracionFrontBackTest`).  
* **César Eduardo Meza Escobar (`Ceduardome1`)** asume íntegramente la **Capa Backend — Lógica de Negocio y Persistencia**, desarrollada en un **orden estricto de 8 pasos** según sus dependencias internas.

### Capa Frontend — Pantallas de Consola (Responsable: José Ernesto Ayala Rodríguez — 6 Pull Requests hacia `main`)

* *(Implementado por Ernesto; integración progresiva en 6 PRs independientes vinculando sus sub-issues con `Closes #ID`)*:  
  - [x] **PR-F1 (`US-01` — Menú principal):** `#12` Diseño de flujo y opciones *(1 h)*, `#13` Implementación del menú en consola *(3 h)*, `#14` Pruebas unitarias del menú `CP-01` a `CP-03` *(2 h)*.  
  - [x] **PR-F2 (`US-04` y `US-06` — Mensajes de desenlace y Dificultad):** `#22` Mensajes de victoria/derrota y retorno al menú *(1 h)*, `#25` Submenú de selección de dificultad con validación *(1 h)*.  
  - [x] **PR-F3 (`US-05` — Dibujo ASCII progresivo):** `#27` Diseño de etapas del cadalso *(1 h)*, `#28` Renderizado ASCII según intentos restantes *(2 h)*, `#29` Pruebas del renderizador `CP-14` y `CP-15` *(1 h)*.  
  - [x] **PR-F4 (`US-08` y `US-11` — Pantalla de Configuración):** `#34` Opción de activar/desactivar normalización de acentos *(1 h)*, `#43` Opción de configuración de semilla en consola *(1 h)*.  
  - [x] **PR-F5 (`US-09` — Vista de Puntuaciones Top 10):** `#37` Visualización tabular formateada del ranking Top 10 en consola *(2 h)*.  
  - [x] **PR-F6 (`US-10` — Pantalla de Ayuda):** `#39` Redacción de reglas, comandos y ejemplo de partida *(1 h)*, `#40` Implementación de vista de Ayuda *(1 h)*, `#41` Pruebas de pantalla de Ayuda `CP-24` y `CP-25` *(1 h)*.
  - [x] **Integración E2E (`INT-01` a `INT-07`):** Suite `IntegracionFrontBackTest` y `ProcesoJuego` ejecutada sobre el ensamblaje real Frontend ↔ Backend.

### Capa Backend — Lógica de Negocio y Persistencia (Responsable: César Eduardo Meza Escobar — Orden Secuencial de Dependencia)

* *(Implementado por César siguiendo estrictamente este orden de dependencia)*:  
  - [x] **Paso 1 — `US-06` (Nivel de dificultad):**  
    - [x] `#24` Implementar `Dificultad` (`FACIL` \= 10, `MEDIA` \= 7 \[por defecto\], `DIFICIL` \= 5 intentos) *(2 h)*.  
    - [x] `#26` Implementar pruebas unitarias de dificultad (`CP-12` y `CP-13`) *(1 h)*.  
  - [x] **Paso 2 — `US-02` (Inicio de partida y enmascaramiento):**  
    - [x] `#15` Diseñar entidades `PalabraOculta`, `EstadoPartida` y clase base `servicios.JuegoAhorcado` implementando `app.dtos.ServicioJuego` *(1 h)*.  
    - [x] `#16` Implementar inicio de partida con palabra en guiones (`_`), `0` aciertos y `VistaPartida.palabraSecreta` vacía mientras `EstadoJuego == EN_CURSO` *(3 h)*.  
    - [x] `#17` Implementar pruebas unitarias de inicio de partida (`CP-04` y `CP-05`) *(2 h)*.  
  - [x] **Paso 3 — `US-03` (Validación de letras y progreso):**  
    - [x] `#18` Implementar validación de una sola letra `A–Z` y detección de letras repetidas sin penalización *(3 h)*.  
    - [x] `#19` Implementar revelado de todas las posiciones de la letra acertada y decremento de intentos en fallo retornando `ResultadoIntento` *(3 h)*.  
    - [x] `#20` Implementar pruebas unitarias TDD de letras (`CP-06` a `CP-09`) *(3 h)*.  
  - [x] **Paso 4 — `US-04` (Detección de victoria o derrota):**  
    - [x] `#21` Implementar transición automática de `EstadoJuego` a `GANADA` al descubrir la palabra o `PERDIDA` cuando `intentos == 0` (revelando `palabraSecreta`) *(2 h)*.  
    - [x] `#23` Implementar pruebas unitarias de fin de partida (`CP-10` y `CP-11`) *(2 h)*.  
  - [x] **Paso 5 — `US-07` (Diccionario externo por archivo):**  
    - [x] `#30` Implementar lectura de `palabras.txt` (formato `DIFICULTAD;PALABRA`, ignorando líneas vacías y comentarios `#`) desde `AHORCADO_DATA_DIR` (o `resources` como respaldo) *(3 h)*.  
    - [x] `#31` Implementar selección aleatoria de palabra filtrada por la dificultad activa *(2 h)*.  
    - [x] `#32` Implementar pruebas unitarias de carga y filtrado de diccionario (`CP-16` a `CP-18`) *(2 h)*.  
  - [x] **Paso 6 — `US-08` (Normalización de acentos):**  
    - [x] `#33` Implementar equivalencia canónica configurable de acentos (`A` \= `Á`, `E` \= `É`, etc.) *(2 h)*.  
    - [x] `#35` Implementar pruebas unitarias de normalización activada/desactivada (`CP-19` y `CP-20`) *(1 h)*.  
  - [x] **Paso 7 — `US-11` (Semilla reproducible):**  
    - [x] `#42` Implementar semilla configurable en `java.util.Random` (misma semilla \= misma palabra; `null` \= aleatorio) *(1 h)*.  
    - [x] `#44` Implementar pruebas unitarias de reproducibilidad determinista (`CP-26` y `CP-27`) *(1 h)*.  
  - [x] **Paso 8 — `US-09` (Persistencia y Top 10 en CSV):**  
    - [x] `#36` Implementar cálculo de puntaje en backend y persistencia en `puntuaciones.csv` dentro de `AHORCADO_DATA_DIR` (sin base de datos SQLite), ordenando el Top 10 descendentemente *(3 h)*.  
    - [x] `#38` Implementar pruebas unitarias de cálculo de puntos, escritura CSV y ordenamiento Top 10 (`CP-21` a `CP-23`) *(2 h)*.

---

## 1\. Arquitectura de Desacoplamiento (SPI) y Entorno Docker

### 1.1 Contrato de Conexión entre Frontend y Backend

1. **Interfaz única de comunicación:** Todos los DTOs y contratos residen en el paquete `backend/src/main/java/app/dtos` (`app.dtos.*`). El módulo `frontend` (a cargo de **Ernesto**) interactúa exclusivamente con la interfaz `app.dtos.ServicioJuego`.  
2. **Descubrimiento automático (`ServiceLoader`):** La implementación concreta `servicios.JuegoAhorcado` (a cargo de **César**) posee un constructor público sin parámetros y se registra mediante una única línea (`servicios.JuegoAhorcado`) en el archivo `backend/src/main/resources/META-INF/services/app.dtos.ServicioJuego`.  
3. **Separación estricta de responsabilidades:**  
   * El **Backend (César)** no retorna cadenas de texto ni mensajes de interfaz; devuelve exclusivamente tipos enumerados (`ResultadoIntento`, `EstadoJuego`) y objetos de transferencia (`VistaPartida`, `Puntuacion`).  
   * El **Frontend (Ernesto)** traduce los valores enumerados a mensajes legibles en consola.  
   * Mientras `EstadoJuego` sea `EN_CURSO`, el atributo `VistaPartida.palabraSecreta` se mantiene vacío para evitar exposición anticipada; solo se revela al finalizar la partida.  
   * El cálculo numérico de puntos para el registro de `Puntuacion` se realiza íntegramente en el Backend.

### 1.2 Configuración de Persistencia en Contenedor Docker

* El Backend consulta la variable de entorno `AHORCADO_DATA_DIR` (definida como `/app/data` dentro del contenedor Docker; si no existe en ejecución local, utiliza la carpeta relativa `data/`).  
* **Diccionario (`palabras.txt`):** Si existe dentro de `AHORCADO_DATA_DIR`, se carga dicho archivo externo; en caso contrario, se utiliza el archivo embebido en `src/main/resources/palabras.txt`.  
* **Puntuaciones (`puntuaciones.csv`):** Se almacena y consulta como archivo de texto plano CSV dentro de `AHORCADO_DATA_DIR`, cumpliendo la restricción de especificación de prescindir de bases de datos (eliminando el uso de SQLite).

---

## 2\. Planificación de Sprints y Distribución del Backlog

| Sprint | Objetivo del Sprint | PBIs Asignados | Story Points | Tareas | Horas |
| :---- | :---- | :---- | :---: | :---: | :---: |
| **Sprint 1** | **MVP jugable sin persistencia:** Menú principal, dificultad (`10/7/5`), inicio con guiones, validación `A–Z`, victoria/derrota y conexión SPI `ServicioJuego`. | `US-01`, `US-02`, `US-03`, `US-04`, `US-06` | 14 | 15 | 30 h |
| **Sprint 2** | **Valor adicional y calidad:** Dibujo ASCII, diccionario `palabras.txt`, normalización de acentos, Top 10 en `puntuaciones.csv`, ayuda, semilla y cobertura $\ge 70\%$. | `US-05`, `US-07`, `US-08`, `US-09`, `US-10`, `US-11` | 12 | 18 | 28 h |
| **Total** |  | **11 PBIs** | **26** | **33** | **58 h** |

---

## 3\. Product Backlog Pulido y Pruebas de Aceptación

### 3.1 Historias del Sprint 1 (MVP Jugable)

#### **US-01 (\#1): Menú principal**

* **Prioridad:** Must \| **Esfuerzo:** 2 SP \| **Sprint:** 1 \| **Tareas:** `#12` (Diseño \- Ernesto), `#13` (Front \- Ernesto), `#14` (Pruebas \- Ernesto)  
* **Historia de Usuario:** Como jugador, quiero visualizar un menú principal navegable al iniciar la aplicación, para elegir entre jugar, configurar opciones, consultar ayuda o salir.  
* **Criterios de Aceptación:**  
  * **DADO** que se ejecuta la aplicación en consola, **CUANDO** carga la pantalla inicial, **ENTONCES** se despliega un menú con las 6 opciones (`Nueva partida`, `Dificultad`, `Puntuaciones`, `Ayuda`, `Configuración`, `Salir`).  
  * **DADO** que el menú principal está visible, **CUANDO** el usuario ingresa una opción válida, **ENTONCES** redirige al módulo correspondiente; y **CUANDO** ingresa una opción inválida, **ENTONCES** muestra un aviso sin terminar abruptamente.  
* **Pruebas de Aceptación:**  
  * **CP-01:** Iniciar `App` $\rightarrow$ muestra las 6 opciones numeradas del menú principal.  
  * **CP-02:** Ingresar opción `6` (`Salir`) $\rightarrow$ muestra despedida y termina con código `0`.  
  * **CP-03:** Ingresar `"0"`, `"9"` o `"hola"` $\rightarrow$ mensaje de opción inválida y reimpresión del menú.

#### **US-02 (\#2): Iniciar partida con palabra oculta en guiones**

* **Prioridad:** Must \| **Esfuerzo:** 3 SP \| **Sprint:** 1 \| **Tareas:** `#15` (Diseño \- César), `#16` (Back \- César), `#17` (Pruebas \- César)  
* **Historia de Usuario:** Como jugador, quiero iniciar una nueva partida y ver la palabra secreta representada con guiones bajos, para conocer su longitud sin descubrir las letras.  
* **Criterios de Aceptación:**  
  * **DADO** que estoy en el menú principal, **CUANDO** selecciono `Nueva partida`, **ENTONCES** el sistema elige una palabra, muestra guiones bajos (`_`) por cada letra, inicia aciertos en `0`, asigna intentos según la dificultad y mantiene `VistaPartida.palabraSecreta` vacía mientras el estado sea `EN_CURSO`.  
* **Pruebas de Aceptación:**  
  * **CP-04:** Iniciar partida con palabra `"JAVA"` $\rightarrow$ progreso `_ _ _ _`, `0` aciertos y `palabraSecreta` vacía en `EN_CURSO`.  
  * **CP-05:** Iniciar una segunda partida tras haber jugado $\rightarrow$ reinicia letras usadas, fallos y máscara.

#### **US-03 (\#3): Ingresar letras válidas y actualizar progreso**

* **Prioridad:** Must \| **Esfuerzo:** 5 SP \| **Sprint:** 1 \| **Tareas:** `#18` (Back \- César), `#19` (Back \- César), `#20` (Pruebas \- César)  
* **Historia de Usuario:** Como jugador, quiero introducir letras de la `A` a la `Z` y ver el avance de la palabra o el descuento de intentos, para deducir la palabra secreta.  
* **Criterios de Aceptación:**  
  * **DADO** una partida en curso, **CUANDO** ingreso una sola letra alfabética (`A-Z`) no repetida que existe en la palabra, **ENTONCES** retorna `ResultadoIntento.ACIERTO`, revela todas sus posiciones exactas y conserva los intentos.  
  * **DADO** una partida en curso, **CUANDO** ingreso una letra válida no repetida ausente en la palabra, **ENTONCES** retorna `ResultadoIntento.FALLO`, la registra en descartes y resta `1` intento.  
  * **DADO** una partida en curso, **CUANDO** ingreso una letra repetida o una cadena inválida (más de un carácter, número o símbolo), **ENTONCES** retorna el enum de validación correspondiente sin restar intentos.  
* **Pruebas de Aceptación:**  
  * **CP-06:** Palabra `"CASA"`, ingresar `'a'` $\rightarrow$ progreso `_ A _ A`, intentos intactos.  
  * **CP-07:** Palabra `"CASA"`, ingresar `'Z'` $\rightarrow$ progreso `_ _ _ _`, intentos decrementados en `1`, `'Z'` registrada.  
  * **CP-08:** Ingresar `'A'` dos veces seguidas $\rightarrow$ enum de letra repetida; intentos sin cambios.  
  * **CP-09:** Ingresar `'7'`, `"AB"` o vacío $\rightarrow$ enum de entrada inválida; intentos sin cambios.

#### **US-04 (\#4): Finalizar partida por victoria o derrota**

* **Prioridad:** Must \| **Esfuerzo:** 2 SP \| **Sprint:** 1 \| **Tareas:** `#21` (Back \- César), `#22` (Front \- Ernesto), `#23` (Pruebas \- César)  
* **Historia de Usuario:** Como jugador, quiero que la partida concluya automáticamente al descubrir toda la palabra o al quedarme sin intentos, para conocer el resultado y volver al menú.  
* **Criterios de Aceptación:**  
  * **DADO** una partida en curso, **CUANDO** se adivina la última letra con intentos $\geq 1$, **ENTONCES** `EstadoJuego` cambia a `GANADA`, se calcula el puntaje en el backend y el frontend muestra el mensaje de victoria.  
  * **DADO** una partida en curso, **CUANDO** un fallo reduce los intentos restantes a `0`, **ENTONCES** `EstadoJuego` cambia a `PERDIDA`, `VistaPartida.palabraSecreta` revela la palabra oculta y el frontend muestra la derrota.  
* **Pruebas de Aceptación:**  
  * **CP-10:** Palabra `"SOL"`, acertar `'S'`, `'O'`, `'L'` $\rightarrow$ estado `GANADA` y mensaje de victoria.  
  * **CP-11:** Palabra `"SOL"`, fallar hasta `0` intentos $\rightarrow$ estado `PERDIDA`, `palabraSecreta` igual a `"SOL"` y mensaje de derrota.

#### **US-06 (\#5): Elegir nivel de dificultad**

* **Prioridad:** Must \| **Esfuerzo:** 2 SP \| **Sprint:** 1 \| **Tareas:** `#24` (Back \- César), `#25` (Front \- Ernesto), `#26` (Pruebas \- César)  
* **Historia de Usuario:** Como jugador, quiero seleccionar la dificultad (`FACIL`, `MEDIA` o `DIFICIL`), para ajustar la cantidad de intentos permitidos antes de iniciar partida.  
* **Criterios de Aceptación:**  
  * **DADO** el inicio del sistema, **CUANDO** no se ha cambiado la dificultad, **ENTONCES** el valor por defecto es `MEDIA` (`7` intentos).  
  * **DADO** el submenú `Dificultad`, **CUANDO** selecciono `FACIL`, `MEDIA` o `DIFICIL`, **ENTONCES** se fijan los intentos máximos en `10`, `7` o `5` respectivamente.  
* **Pruebas de Aceptación:**  
  * **CP-12:** Seleccionar `FACIL` (`10`), `MEDIA` (`7`) y `DIFICIL` (`5`) $\rightarrow$ intentos máximos asignados correctamente.  
  * **CP-13:** Ingresar opción inválida en menú de dificultad $\rightarrow$ aviso de error sin alterar la dificultad vigente.

### 3.2 Historias del Sprint 2 (Valor Adicional y Calidad)

#### **US-05 (\#6): Dibujo ASCII progresivo del ahorcado**

* **Prioridad:** Should \| **Esfuerzo:** 2 SP \| **Sprint:** 2 \| **Tareas:** `#27` (Diseño \- Ernesto), `#28` (Front \- Ernesto), `#29` (Pruebas \- Ernesto)  
* **Historia de Usuario:** Como jugador, quiero ver una representación gráfica en arte ASCII del ahorcado que avance con cada fallo, para visualizar cuántos intentos me quedan.  
* **Criterios de Aceptación:**  
  * **DADO** una partida en curso, **CUANDO** ocurre un fallo, **ENTONCES** el frontend renderiza la etapa del dibujo ASCII proporcional a los intentos restantes respecto al máximo; si acierto, el dibujo no cambia.  
* **Pruebas de Aceptación:**  
  * **CP-14:** Iniciar en Difícil (`5` intentos) y fallar `1` letra $\rightarrow$ avanza de horca vacía a cabeza dibujada.  
  * **CP-15:** Llegar a `0` intentos restantes $\rightarrow$ renderiza la figura completa del ahorcado.

#### **US-07 (\#7): Selección de palabra desde diccionario por archivo**

* **Prioridad:** Should \| **Esfuerzo:** 3 SP \| **Sprint:** 2 \| **Tareas:** `#30` (Back \- César), `#31` (Back \- César), `#32` (Pruebas \- César)  
* **Historia de Usuario:** Como jugador, quiero que las palabras secretas se carguen desde un archivo externo (`palabras.txt`) en formato `DIFICULTAD;PALABRA`, para tener variedad de partidas sin recompilar el código.  
* **Criterios de Aceptación:**  
  * **DADO** un archivo `palabras.txt` (en `AHORCADO_DATA_DIR` o en `resources`), **CUANDO** inicio partida, **ENTONCES** el backend lee las líneas con formato `DIFICULTAD;PALABRA`, ignora líneas vacías y comentarios iniciados con `#`, filtra por la dificultad activa y selecciona una palabra al azar.  
* **Pruebas de Aceptación:**  
  * **CP-16:** Archivo `palabras.txt` con entradas `FACIL;CASA`, `DIFICIL;ALGORITMO`, líneas vacías y `# comentarios` $\rightarrow$ carga limpia sin errores.  
  * **CP-17:** Iniciar partida en `FACIL` vs. `DIFICIL` $\rightarrow$ elige únicamente palabras etiquetadas con esa dificultad.  
  * **CP-18:** Archivo externo ausente en `AHORCADO_DATA_DIR` $\rightarrow$ recurre automáticamente al `palabras.txt` de `resources`.

#### **US-08 (\#8): Normalizar acentos en entrada y palabra**

* **Prioridad:** Could \| **Esfuerzo:** 2 SP \| **Sprint:** 2 \| **Tareas:** `#33` (Back \- César), `#34` (Front \- Ernesto), `#35` (Pruebas \- César)  
* **Historia de Usuario:** Como usuario, quiero activar o desactivar la normalización de acentos, para que al ingresar `'A'` o `'Á'` ambas coincidan con vocales acentuadas en la palabra oculta.  
* **Criterios de Aceptación:**  
  * **DADO** que la normalización de acentos está activada en `Configuración`, **CUANDO** la palabra contiene `'Á'` e ingreso `'A'` (o viceversa), **ENTONCES** el backend la evalúa como `ACIERTO` y revela la letra; si está desactivada, las evalúa como letras distintas.  
* **Pruebas de Aceptación:**  
  * **CP-19:** Normalización `ON`, palabra `"ÁRBOL"`, ingresar `'A'` $\rightarrow$ `ACIERTO`, revela `Á _ _ _ _`.  
  * **CP-20:** Normalización `OFF`, palabra `"ÁRBOL"`, ingresar `'A'` $\rightarrow$ `FALLO`, resta `1` intento.

#### **US-09 (\#9): Registrar y mostrar puntuaciones Top 10**

* **Prioridad:** Should \| **Esfuerzo:** 3 SP \| **Sprint:** 2 \| **Tareas:** `#36` (Back \- César), `#37` (Front \- Ernesto), `#38` (Pruebas \- César)  
* **Historia de Usuario:** Como jugador, quiero guardar mi resultado al ganar una partida en un archivo de texto plano (`puntuaciones.csv`) y consultar el ranking Top 10 ordenado de mayor a menor.  
* **Criterios de Aceptación:**  
  * **DADO** una partida ganada, **CUANDO** confirmo guardar con mi nombre, **ENTONCES** el backend calcula el puntaje y lo persiste en `AHORCADO_DATA_DIR/puntuaciones.csv` (sin base de datos), y la consulta Top 10 devuelve hasta los 10 mejores registros ordenados descendentemente por puntos.  
* **Pruebas de Aceptación:**  
  * **CP-21:** Ganar partida y guardar con nombre `"César"` $\rightarrow$ persiste fila en `puntuaciones.csv` con puntaje calculado por el backend.  
  * **CP-22:** Archivo `puntuaciones.csv` con 12 registros $\rightarrow$ devuelve exactamente 10 ordenados de mayor a menor puntaje.  
  * **CP-23:** Consultar Top 10 sin registros previos $\rightarrow$ devuelve lista vacía controlada sin error.

#### **US-10 (\#10): Pantalla de ayuda con reglas y ejemplo**

* **Prioridad:** Could \| **Esfuerzo:** 1 SP \| **Sprint:** 2 \| **Tareas:** `#39` (Doc \- Ernesto), `#40` (Front \- Ernesto), `#41` (Pruebas \- Ernesto)  
* **Historia de Usuario:** Como usuario, quiero consultar una sección de ayuda con las reglas del juego, comandos y un ejemplo de partida, para entender cómo jugar rápidamente.  
* **Criterios de Aceptación:**  
  * **DADO** el menú principal, **CUANDO** selecciono `Ayuda`, **ENTONCES** se muestran las reglas, los intentos por dificultad (`10/7/5`), comandos válidos y un ejemplo de partida, regresando al menú al confirmar.  
* **Pruebas de Aceptación:**  
  * **CP-24:** Seleccionar `Ayuda` $\rightarrow$ imprime reglas, dificultades y ejemplo.  
  * **CP-25:** Confirmar retorno $\rightarrow$ regresa al menú principal sin alterar estado.

#### **US-11 (\#11): Semilla configurable para reproducibilidad**

* **Prioridad:** Could \| **Esfuerzo:** 1 SP \| **Sprint:** 2 \| **Tareas:** `#42` (Back \- César), `#43` (Front \- Ernesto), `#44` (Pruebas \- César)  
* **Historia de Usuario:** Como estudiante desarrollador, quiero configurar una semilla numérica para el generador aleatorio, para que la selección de palabras sea determinista durante las pruebas.  
* **Criterios de Aceptación:**  
  * **DADO** una semilla numérica fija, **CUANDO** inicio partidas con el mismo diccionario y dificultad, **ENTONCES** la misma semilla produce exactamente la misma palabra; si la semilla es `null`, la selección es aleatoria.  
* **Pruebas de Aceptación:**  
  * **CP-26:** Configurar semilla `42` en dos partidas $\rightarrow$ ambas seleccionan exactamente la misma palabra.  
  * **CP-27:** Configurar semilla `null` $\rightarrow$ el generador opera de forma aleatoria estándar.

---

## 4\. Tabla Maestra de Tareas (33 Sub-Issues)

| Tarea | PBI | Descripción | Capa | Responsable | Tipo | Horas | Sprint |
| :---: | :---: | :---- | :---- | :---- | :---- | :---: | :---: |
| `#12` | US-01 | Diseñar router y opciones del menú principal | Frontend | Ernesto | Diseño | 1 h | 1 |
| `#13` | US-01 | Implementar menú principal y validación de entradas | Frontend | Ernesto | Desarrollo | 3 h | 1 |
| `#14` | US-01 | Pruebas unitarias del menú (`CP-01` a `CP-03`) | Frontend | Ernesto | Pruebas | 2 h | 1 |
| `#15` | US-02 | Diseñar `PalabraOculta`, `EstadoPartida` y SPI `JuegoAhorcado` | Backend | César | Diseño | 1 h | 1 |
| `#16` | US-02 | Implementar inicio de partida con guiones y `palabraSecreta` oculta | Backend | César | Desarrollo | 3 h | 1 |
| `#17` | US-02 | Pruebas unitarias de inicio de partida (`CP-04`, `CP-05`) | Backend | César | Pruebas | 2 h | 1 |
| `#18` | US-03 | Implementar validación `A–Z` (1 carácter) y repetidas | Backend | César | Desarrollo | 3 h | 1 |
| `#19` | US-03 | Implementar revelado de posiciones e intentos (`ResultadoIntento`) | Backend | César | Desarrollo | 3 h | 1 |
| `#20` | US-03 | Pruebas TDD de procesamiento de letras (`CP-06` a `CP-09`) | Backend | César | Pruebas | 3 h | 1 |
| `#21` | US-04 | Implementar reglas de fin de partida (`GANADA` / `PERDIDA`) | Backend | César | Desarrollo | 2 h | 1 |
| `#22` | US-04 | Implementar mensajes de victoria/derrota en consola | Frontend | Ernesto | Desarrollo | 1 h | 1 |
| `#23` | US-04 | Pruebas unitarias de fin de partida (`CP-10`, `CP-11`) | Backend | César | Pruebas | 2 h | 1 |
| `#24` | US-06 | Implementar dificultad `FACIL` (10), `MEDIA` (7), `DIFICIL` (5) | Backend | César | Desarrollo | 2 h | 1 |
| `#25` | US-06 | Implementar submenú de dificultad en consola | Frontend | Ernesto | Desarrollo | 1 h | 1 |
| `#26` | US-06 | Pruebas unitarias de dificultad (`CP-12`, `CP-13`) | Backend | César | Pruebas | 1 h | 1 |
| `#27` | US-05 | Diseñar etapas gráficas del dibujo ASCII | Frontend | Ernesto | Diseño | 1 h | 2 |
| `#28` | US-05 | Implementar renderizador ASCII según intentos restantes | Frontend | Ernesto | Desarrollo | 2 h | 2 |
| `#29` | US-05 | Pruebas del renderizador ASCII (`CP-14`, `CP-15`) | Frontend | Ernesto | Pruebas | 1 h | 2 |
| `#30` | US-07 | Implementar lectura de `palabras.txt` (`DIFICULTAD;PALABRA`, `#`) | Backend | César | Desarrollo | 3 h | 2 |
| `#31` | US-07 | Implementar selección aleatoria por dificultad (`AHORCADO_DATA_DIR`) | Backend | César | Desarrollo | 2 h | 2 |
| `#32` | US-07 | Pruebas unitarias de diccionario (`CP-16` a `CP-18`) | Backend | César | Pruebas | 2 h | 2 |
| `#33` | US-08 | Implementar normalización configurable de acentos (`A` \= `Á`) | Backend | César | Desarrollo | 2 h | 2 |
| `#34` | US-08 | Implementar opción de acentos en menú Configuración | Frontend | Ernesto | Desarrollo | 1 h | 2 |
| `#35` | US-08 | Pruebas unitarias de acentos (`CP-19`, `CP-20`) | Backend | César | Pruebas | 1 h | 2 |
| `#36` | US-09 | Implementar cálculo de puntos y guardado en `puntuaciones.csv` | Backend | César | Desarrollo | 3 h | 2 |
| `#37` | US-09 | Implementar visualización tabular Top 10 en consola | Frontend | Ernesto | Desarrollo | 2 h | 2 |
| `#38` | US-09 | Pruebas unitarias de CSV y ordenamiento Top 10 (`CP-21` a `CP-23`) | Backend | César | Pruebas | 2 h | 2 |
| `#39` | US-10 | Redactar reglas, comandos y ejemplo de partida | Frontend | Ernesto | Documentación | 1 h | 2 |
| `#40` | US-10 | Implementar pantalla de Ayuda en consola | Frontend | Ernesto | Desarrollo | 1 h | 2 |
| `#41` | US-10 | Pruebas de pantalla de Ayuda (`CP-24`, `CP-25`) | Frontend | Ernesto | Pruebas | 1 h | 2 |
| `#42` | US-11 | Implementar semilla configurable (`Long` / `null`) en `Random` | Backend | César | Desarrollo | 1 h | 2 |
| `#43` | US-11 | Implementar opción de semilla en menú Configuración | Frontend | Ernesto | Desarrollo | 1 h | 2 |
| `#44` | US-11 | Pruebas unitarias de reproducibilidad (`CP-26`, `CP-27`) | Backend | César | Pruebas | 1 h | 2 |

---

## 5\. Reglas Obligatorias por Pull Request, Flujo Git/Fork y Calidad

### 5.1 Flujo Obligatorio de Ramas, Integración en `main` Local, Fork y PR

Para evitar que funcionalidades terminadas queden aisladas en ramas `feature/*` sin integrarse antes de subir cambios al fork y abrir el Pull Request (`Ceduardome1:main` $\rightarrow$ `JEAR1904:main`), cada historia de usuario en `backend` debe seguir estrictamente este ciclo completo:

1. **Partir de `main` local limpio y actualizado:**
   ```bash
   git checkout main
   git status
   git checkout -b feature/us-XX-nombre
   ```
2. **Desarrollar la historia con disciplina TDD en la rama aislada:**
   * Commit 1 (Rojo): `test(us-XX): ...` con las pruebas unitarias correspondientes.
   * Commit 2 (Verde + Refactor): `feat(us-XX): ...` con la implementación que pasa las pruebas y cumple Checkstyle, SpotBugs y JaCoCo.
   * Validar la rama localmente con `mvn -B -pl backend verify` (o `mvn -B verify`).
3. **Fusionar obligatoriamente la rama terminada en `main` local (`--no-ff`):**
   * Al terminar una historia —**antes** de iniciar la siguiente o dar por concluida la entrega— integrarla siempre en `main` local conservando la trazabilidad de la rama:
     ```bash
     git checkout main
     git merge --no-ff feature/us-XX-nombre -m "Merge branch 'feature/us-XX-nombre' into main"
     ```
   * **Nunca acumular ramas `feature/us-XX-*` concluidas sin fusionar en `main` local.**
4. **Auditoría local previa a la publicación:**
   * Comprobar que ninguna rama terminada quedó sin integrar:
     ```bash
     git branch --no-merged main
     ```
     *(Debe estar vacío para todas las historias implementadas.)*
   * Ejecutar la verificación completa del proyecto sobre `main` local:
     ```bash
     mvn -B clean verify
     ```
5. **Publicación controlada al Fork y Pull Request (solo tras revisión y autorización del desarrollador):**
   * El agente mantiene el candado de seguridad local y **no ejecuta `git push` ni `gh pr create` sin autorización expresa**.
   * Una vez aprobado el estado de `main` local, publicar en orden:
     ```bash
     git push rem main
     ```
   * Crear o actualizar el Pull Request desde **`Ceduardome1:main`** hacia **`JEAR1904:main`** incluyendo en la descripción `Closes #ID` por cada sub-issue cubierto.

### 5.2 Lista de Cotejo Obligatoria de Calidad

Cada Pull Request hacia `main` debe cumplir estrictamente las siguientes reglas verificadas en revisión por pares y en el pipeline de GitHub Actions:

1. **Aislamiento por rama e integración en `main` local:** Una rama `feature/us-XX-nombre` por cada historia de usuario, fusionada con `--no-ff` en `main` local al concluir.  
2. **Disciplina TDD:** Realizar primero el commit `test:` con la prueba unitaria fallando, seguido del commit `feat:` con la implementación que hace pasar la prueba.  
3. **Verificación local previa al push:** Ejecutar `mvn -B clean verify` desde la raíz del proyecto asegurando `BUILD SUCCESS` con JDK 17.  
4. **Cobertura mínima por módulo:** **JaCoCo** exige al menos **70 % de cobertura** tanto en `backend` como en `frontend`.  
5. **Reglas de estilo Checkstyle:** Sangría de **4 espacios**, uso obligatorio de llaves `{}` en bloques, longitud máxima de **120 caracteres** por línea y prohibición de importaciones con comodín (`import ...*;`).  
6. **Cierre y trazabilidad en GitHub:** Incluir `Closes #numero` por cada tarea cubierta en la descripción del PR, solicitar revisión del compañero y actualizar a **`0` horas restantes** las tareas en el tablero antes de realizar el *merge*.

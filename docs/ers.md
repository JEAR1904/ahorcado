# ESPECIFICACIÓN DE REQUERIMIENTOS DE SOFTWARE (ERS)
**Proyecto:** Juego de Consola «Ahorcado» en Java (`Scrum + XP`)  
**Institución:** Instituto Tecnológico de Culiacán — Ingeniería en Sistemas Computacionales  
**Versión:** 2.1 (Especificación Definitiva Sincronizada con Implementación Final)

---

## 1. Visión General y Alcance del Producto

### 1.1 Propósito del Sistema
Desarrollar un juego de consola «Ahorcado» en **Java 17+** aplicando prácticas de **Scrum** y **eXtreme Programming (XP)** (TDD, refactorización continua, integración continua y revisión por pares). El jugador intenta descubrir una palabra secreta introduciendo letras antes de agotar los intentos permitidos según la dificultad seleccionada.

### 1.2 Frontera Arquitectónica del Equipo (Separación de Capas)
El sistema está dividido en dos módulos Maven desacoplados que se comunican únicamente mediante contratos Java (`app.dtos.*`) descubiertos en tiempo de ejecución:

1. **Capa de Presentación (`frontend` — Fuera del alcance de implementación de Backend):**
   * Responsable de los menús de consola, entrada/salida estándar, renderizado del arte ASCII progresivo, formateo de tablas y traducción de enumerados a mensajes legibles para el usuario.
   * Cubre las historias/tareas de interfaz de usuario: `US-01` (`#12`, `#13`, `#14`), `US-04` (`#22`), `US-05` (`#27`, `#28`, `#29`), `US-06` (`#25`), `US-08` (`#34`), `US-09` (`#37`), `US-10` (`#39`, `#40`, `#41`) y `US-11` (`#43`).
2. **Capa de Negocio e Infraestructura (`backend` — Alcance exclusivo del Agente):**
   * Responsable del dominio del juego, reglas de negocio, validación de entradas, cálculo de puntajes, selección aleatoria reproducible, lectura del diccionario externo y persistencia en archivos de texto plano.
   * Cubre íntegramente las historias y tareas de negocio e infraestructura:
     * **Paso 1:** `US-06` (`#24`, `#26`) — Gestión de niveles de dificultad.
     * **Paso 2:** `US-02` (`#15`, `#16`, `#17`) — Inicialización de partida y enmascaramiento.
     * **Paso 3:** `US-03` (`#18`, `#19`, `#20`) — Procesamiento y validación de letras.
     * **Paso 4:** `US-04` (`#21`, `#23`) — Evaluación de victoria o derrota.
     * **Paso 5:** `US-07` (`#30`, `#31`, `#32`) — Carga y filtrado de diccionario por archivo.
     * **Paso 6:** `US-08` (`#33`, `#35`) — Normalización configurable de acentos.
     * **Paso 7:** `US-11` (`#42`, `#44`) — Generación aleatoria determinista mediante semilla.
     * **Paso 8:** `US-09` (`#36`, `#38`) — Cálculo de puntaje y persistencia Top 10 en CSV.

---

## 2. Arquitectura Limpia y Modular (Capa de Negocio e Infraestructura)

### 2.1 Contrato SPI (`app.dtos.*`)
* **Paquete de contratos:** `backend/src/main/java/app/dtos/`.
* **Punto de entrada SPI:** La clase `servicios.JuegoAhorcado` implementa `app.dtos.ServicioJuego`, expone un constructor público sin parámetros y se registra mediante una única línea (`servicios.JuegoAhorcado`) en `backend/src/main/resources/META-INF/services/app.dtos.ServicioJuego`.
* **Reglas de aislamiento de dominio:**
  * El módulo `backend` **nunca** devuelve mensajes o cadenas destinadas a consola; devuelve exclusivamente enums (`ResultadoIntento`, `EstadoJuego`) y objetos de transferencia (`VistaPartida`, `Puntuacion`).
  * Mientras `EstadoJuego == EN_CURSO`, `VistaPartida.palabraSecreta` debe permanecer vacía (`""`); solo se revela cuando `EstadoJuego` pasa a `GANADA` o `PERDIDA`.

### 2.2 Patrón de Diseño: Orquestador por Caso de Uso
La fachada SPI `servicios.JuegoAhorcado` actúa como punto de entrada único del módulo `backend`, delegando cada caso de uso (Historia de Usuario) a un **orquestador de servicio dedicado** dentro del paquete `app.casosuso`, desacoplado mediante puertos (`servicios.puertos`) y apoyado en entidades de dominio puras (`dominio`) e infraestructura de archivos y aleatoriedad (`infraestructura`):

```text
backend/src/main/
├── java/
│   ├── app/                                    # Contratos SPI y Orquestadores de Casos de Uso
│   │   ├── dtos/                               # Contratos compartidos con Frontend (SPI)
│   │   │   ├── Dificultad.java
│   │   │   ├── EstadoJuego.java
│   │   │   ├── Puntuacion.java
│   │   │   ├── ResultadoIntento.java
│   │   │   ├── ServicioJuego.java
│   │   │   └── VistaPartida.java
│   │   └── casosuso/                           # Orquestadores por Caso de Uso
│   │       ├── ConfigurarDificultadUC.java     # Orquestador US-06
│   │       ├── ConfigurarJuegoUC.java          # Orquestador US-08 y US-11
│   │       ├── GestionarPuntuacionesUC.java    # Orquestador US-09
│   │       ├── IniciarPartidaUC.java           # Orquestador US-02, US-07 y US-11
│   │       └── ProcesarIntentoLetraUC.java     # Orquestador US-03, US-04 y US-08
│   ├── dominio/                                # Entidades y reglas puras del juego (sin java.io)
│   │   ├── CalculadoraPuntaje.java
│   │   ├── ConfiguracionJuego.java
│   │   ├── EntradaDiccionario.java
│   │   ├── EstadoPartida.java
│   │   ├── NormalizadorAcentos.java
│   │   └── PalabraOculta.java
│   ├── servicios/                              # Fachada SPI y Puertos DIP
│   │   ├── JuegoAhorcado.java                  # Implementación SPI de app.dtos.ServicioJuego
│   │   └── puertos/
│   │       ├── GeneradorAleatorio.java         # Puerto DIP para aleatoriedad con semilla (US-11)
│   │       └── Repositorio.java                # Interfaz única CRUD con DIP (ADR-04)
│   └── infraestructura/                        # Adaptadores de persistencia en archivos y semilla Random
│       ├── DirectorioDatosResolver.java        # Resolución de AHORCADO_DATA_DIR / data/
│       ├── GeneradorAleatorioSemilla.java      # Adaptador Random configurable por semilla
│       ├── RepositorioDiccionarioArchivo.java  # Lectura de palabras.txt + respaldo resources
│       └── RepositorioPuntuacionesCsv.java     # Lectura/escritura de puntuaciones.csv
└── resources/
    ├── META-INF/services/
    │   └── app.dtos.ServicioJuego              # Contiene: servicios.JuegoAhorcado
    └── palabras.txt                            # Diccionario embebido de respaldo
```

### 2.3 Persistencia en Archivos y Entorno Docker (`AHORCADO_DATA_DIR`)
* **Restricción:** Prohibido el uso de bases de datos (todas las clases residuales de SQLite fueron eliminadas del repositorio). Toda persistencia se realiza en texto plano UTF-8.
* **Resolución de directorio de datos:** Consultar la variable de entorno `AHORCADO_DATA_DIR` (en Docker vale `/app/data`); si es nula o está en blanco, utilizar la ruta relativa `data/`.
* **Diccionario (`palabras.txt`):** Si existe `${AHORCADO_DATA_DIR}/palabras.txt`, se lee ese archivo externo; en caso contrario, se carga `classpath:palabras.txt`.
* **Puntuaciones (`puntuaciones.csv`):** Se almacena en `${AHORCADO_DATA_DIR}/puntuaciones.csv`.

---

## 3. Especificación de Reglas de Negocio y Puntaje

### 3.1 Niveles de Dificultad (`US-06`)
* `FACIL`: `10` intentos máximos.
* `MEDIA`: `7` intentos máximos (**valor por defecto** al inicializar el servicio).
* `DIFICIL`: `5` intentos máximos.

### 3.2 Normalización de Acentos (`US-08`)
* Cuando la normalización está **activada**, las vocales con tilde o diéresis (`Á`, `É`, `Í`, `Ó`, `Ú`, `Ü`) se comparan como equivalentes a su vocal base (`A`, `E`, `I`, `O`, `U`), revelando la grafía original de la palabra secreta al acertar. La letra `Ñ` conserva su identidad propia (`Ñ != N`).
* Cuando está **desactivada**, `'A'` y `'Á'` se evalúan como caracteres distintos.

### 3.3 Cálculo de Puntaje y Ranking Top 10 (`US-09`)
* **Cálculo exclusivo en Backend al alcanzar `EstadoJuego.GANADA`:**
  $$\text{Puntos} = \text{Math.round}\Big((\text{intentosRestantes} \times 100 + \text{longitudPalabra} \times 20) \times M_{\text{dificultad}}\Big)$$
  Donde:
  * $M_{\text{FACIL}} = 1.0$
  * $M_{\text{MEDIA}} = 1.5$
  * $M_{\text{DIFICIL}} = 2.0$
* **Formato CSV (`puntuaciones.csv`):**
  * Encabezado: `nombre,palabra,dificultad,intentosRestantes,puntos`
  * Sanitización: Reemplazar comas (`,`) y saltos de línea en `nombre` por espacios antes de escribir.
* **Ordenamiento Top 10:** Descendente por `puntos` (desempate descendente por `intentosRestantes`), limitado a un máximo de `10` registros.

---

## 4. Product Backlog Completo (Historias de Usuario `US-01` a `US-11`)

> **Nota de alcance:** Las historias marcadas como **[Capa Presentación]** corresponden exclusivamente al módulo `frontend` y **no deben ser modificadas ni implementadas** por el agente de Backend.

### Sprint 1 — MVP Jugable sin Persistencia (14 SP)

* **US-01: Menú principal** *(Must | 2 SP | [Capa Presentación — Solo Frontend])*
  * **Historia:** Como jugador, quiero visualizar un menú principal navegable al iniciar la aplicación, para elegir entre jugar, configurar opciones, consultar ayuda o salir.
  * **Criterios de Aceptación:** **DADO** el inicio de la app en consola, **CUANDO** carga la pantalla inicial, **ENTONCES** despliega las 6 opciones (`Nueva partida`, `Dificultad`, `Puntuaciones`, `Ayuda`, `Configuración`, `Salir`) y valida entradas inválidas sin abortar.
  * **Pruebas:** `CP-01`, `CP-02`, `CP-03`.

* **US-02: Iniciar partida con palabra oculta en guiones** *(Must | 3 SP | [Capa Negocio — Paso 2])*
  * **Historia:** Como jugador, quiero iniciar una nueva partida y ver la palabra secreta representada con guiones bajos, para conocer su longitud sin descubrir las letras.
  * **Criterios de Aceptación:** **DADO** que se solicita iniciar una nueva partida, **CUANDO** comienza, **ENTONCES** selecciona una palabra según dificultad, inicializa la máscara con guiones bajos (`_`) por cada letra, establece `0` aciertos, asigna los intentos máximos de la dificultad vigente y mantiene `VistaPartida.palabraSecreta` vacía mientras `EstadoJuego == EN_CURSO`.
  * **Pruebas:** `CP-04`, `CP-05`.

* **US-03: Ingresar letras válidas y actualizar progreso** *(Must | 5 SP | [Capa Negocio — Paso 3])*
  * **Historia:** Como jugador, quiero introducir letras de la `A` a la `Z` y ver el avance de la palabra o el descuento de intentos, para deducir la palabra secreta.
  * **Criterios de Aceptación:**
    * **DADO** una partida `EN_CURSO`, **CUANDO** se ingresa una letra alfabética única no repetida presente en la palabra, **ENTONCES** retorna `ResultadoIntento.ACIERTO`, revela todas sus posiciones y mantiene intactos los intentos restantes.
    * **DADO** una partida `EN_CURSO`, **CUANDO** se ingresa una letra válida no repetida ausente en la palabra, **ENTONCES** retorna `ResultadoIntento.FALLO`, la agrega a letras descartadas y decrementa en `1` los intentos restantes.
    * **DADO** una partida `EN_CURSO`, **CUANDO** se ingresa una letra ya intentada o una entrada no válida (más de 1 carácter, número, símbolo o vacío), **ENTONCES** retorna el enum correspondiente (`REPETIDA` / `INVALIDA`) sin alterar los intentos restantes.
  * **Pruebas:** `CP-06`, `CP-07`, `CP-08`, `CP-09`.

* **US-04: Finalizar partida por victoria o derrota** *(Must | 2 SP | [Capa Negocio — Paso 4 / Mensajes en Frontend])*
  * **Historia:** Como jugador, quiero que la partida concluya automáticamente al descubrir toda la palabra o al quedarme sin intentos, para conocer el resultado y volver al menú.
  * **Criterios de Aceptación:**
    * **DADO** una partida `EN_CURSO`, **CUANDO** se descubre la última letra oculta con intentos $\ge 1$, **ENTONCES** `EstadoJuego` cambia a `GANADA`, se calcula el puntaje en el backend y se revela `palabraSecreta`.
    * **DADO** una partida `EN_CURSO`, **CUANDO** un fallo reduce los intentos restantes a `0`, **ENTONCES** `EstadoJuego` cambia a `PERDIDA` y `VistaPartida.palabraSecreta` revela la palabra oculta.
  * **Pruebas:** `CP-10`, `CP-11`.

* **US-06: Elegir nivel de dificultad** *(Must | 2 SP | [Capa Negocio — Paso 1 / Submenú en Frontend])*
  * **Historia:** Como jugador, quiero seleccionar la dificultad (`FACIL`, `MEDIA` o `DIFICIL`), para ajustar la cantidad de intentos permitidos antes de iniciar partida.
  * **Criterios de Aceptación:** **DADO** el servicio inicializado, **CUANDO** no se ha modificado la dificultad, **ENTONCES** el nivel por defecto es `MEDIA` (`7` intentos); y **CUANDO** se selecciona `FACIL`, `MEDIA` o `DIFICIL`, **ENTONCES** los intentos máximos se fijan en `10`, `7` o `5` respectivamente.
  * **Pruebas:** `CP-12`, `CP-13`.

### Sprint 2 — Valor Adicional y Calidad (12 SP)

* **US-05: Dibujo ASCII progresivo del ahorcado** *(Should | 2 SP | [Capa Presentación — Solo Frontend])*
  * **Historia:** Como jugador, quiero ver una representación gráfica en arte ASCII del ahorcado que avance con cada fallo, para visualizar cuántos intentos me quedan.
  * **Criterios de Aceptación:** **DADO** una partida en curso, **CUANDO** ocurre un fallo, **ENTONCES** el frontend renderiza la etapa ASCII proporcional a los intentos restantes respecto al máximo; si acierto, no cambia.
  * **Pruebas:** `CP-14`, `CP-15`.

* **US-07: Selección de palabra desde diccionario por archivo** *(Should | 3 SP | [Capa Infraestructura/Negocio — Paso 5])*
  * **Historia:** Como jugador, quiero que las palabras secretas se carguen desde un archivo externo (`palabras.txt`) en formato `DIFICULTAD;PALABRA`, para tener variedad de partidas sin recompilar el código.
  * **Criterios de Aceptación:** **DADO** un archivo `palabras.txt` (en `AHORCADO_DATA_DIR` o en `resources`), **CUANDO** se inicia partida, **ENTONCES** el backend lee las líneas `DIFICULTAD;PALABRA`, ignora líneas vacías y comentarios `#`, filtra por la dificultad activa y elige una palabra al azar.
  * **Pruebas:** `CP-16`, `CP-17`, `CP-18`.

* **US-08: Normalizar acentos en entrada y palabra** *(Could | 2 SP | [Capa Negocio — Paso 6 / Opción en Frontend])*
  * **Historia:** Como usuario, quiero activar o desactivar la normalización de acentos, para que al ingresar `'A'` o `'Á'` ambas coincidan con vocales acentuadas en la palabra oculta.
  * **Criterios de Aceptación:** **DADO** la normalización activada, **CUANDO** la palabra contiene `'Á'` e ingreso `'A'` (o viceversa), **ENTONCES** evalúa como `ACIERTO` y revela la letra; si está desactivada, evalúa como `FALLO`.
  * **Pruebas:** `CP-19`, `CP-20`.

* **US-09: Registrar y mostrar puntuaciones Top 10** *(Should | 3 SP | [Capa Infraestructura/Negocio — Paso 8 / Tabla en Frontend])*
  * **Historia:** Como jugador, quiero guardar mi resultado al ganar una partida en un archivo de texto plano (`puntuaciones.csv`) y consultar el ranking Top 10 ordenado de mayor a menor.
  * **Criterios de Aceptación:** **DADO** una partida `GANADA`, **CUANDO** se confirma el registro con un nombre, **ENTONCES** el backend calcula el puntaje, persiste el registro en `AHORCADO_DATA_DIR/puntuaciones.csv` y al consultar el ranking devuelve hasta los 10 mejores registros ordenados descendentemente.
  * **Pruebas:** `CP-21`, `CP-22`, `CP-23`.

* **US-10: Pantalla de ayuda con reglas y ejemplo** *(Could | 1 SP | [Capa Presentación — Solo Frontend])*
  * **Historia:** Como usuario, quiero consultar una sección de ayuda con las reglas del juego, comandos y un ejemplo de partida, para entender cómo jugar rápidamente.
  * **Criterios de Aceptación:** **DADO** el menú principal, **CUANDO** selecciono `Ayuda`, **ENTONCES** muestra reglas, intentos por dificultad y ejemplo, regresando al menú sin alterar estado.
  * **Pruebas:** `CP-24`, `CP-25`.

* **US-11: Semilla configurable para reproducibilidad** *(Could | 1 SP | [Capa Negocio — Paso 7 / Opción en Frontend])*
  * **Historia:** Como estudiante desarrollador, quiero configurar una semilla numérica para el generador aleatorio, para que la selección de palabras sea determinista durante las pruebas.
  * **Criterios de Aceptación:** **DADO** una semilla numérica fija (`Long`), **CUANDO** inicio partidas con el mismo diccionario y dificultad, **ENTONCES** produce exactamente la misma secuencia de palabras; si la semilla es `null`, opera de forma aleatoria estándar.
  * **Pruebas:** `CP-26`, `CP-27`.

---

## 5. Matriz de Casos de Prueba de Aceptación (`CP-01` a `CP-27`)

| ID | Historia | Capa | Caso de Prueba | Entrada | Resultado Esperado |
| :---: | :---: | :---: | :--- | :--- | :--- |
| `CP-01` | US-01 | Frontend | Despliegue de menú | Ejecutar `App` | Muestra las 6 opciones numeradas del menú principal. |
| `CP-02` | US-01 | Frontend | Opción Salir | Ingresar `6` | Muestra despedida y termina con código `0`. |
| `CP-03` | US-01 | Frontend | Opción inválida en menú | Ingresar `"0"`, `"9"` o `"hola"` | Aviso de opción inválida y reimpresión del menú. |
| `CP-04` | US-02 | **Backend** | Enmascaramiento inicial | Iniciar partida con palabra `"JAVA"` | Progreso `_ _ _ _`, `0` aciertos y `palabraSecreta` vacía en `EN_CURSO`. |
| `CP-05` | US-02 | **Backend** | Reinicio limpio de partida | Iniciar segunda partida tras haber jugado | Reinicia letras usadas, fallos, estado y máscara. |
| `CP-06` | US-03 | **Backend** | Acierto múltiple | Palabra `"CASA"`, ingresar `'a'` | Retorna `ACIERTO`, progreso `_ A _ A`, intentos intactos. |
| `CP-07` | US-03 | **Backend** | Fallo de letra | Palabra `"CASA"`, ingresar `'Z'` | Retorna `FALLO`, progreso `_ _ _ _`, intentos `-1`, `'Z'` en descartes. |
| `CP-08` | US-03 | **Backend** | Letra repetida | Ingresar `'A'` dos veces seguidas | Retorna enum de letra repetida; intentos sin cambios. |
| `CP-09` | US-03 | **Backend** | Entrada no válida | Ingresar `'7'`, `"AB"` o `""` | Retorna enum de entrada inválida; intentos sin cambios. |
| `CP-10` | US-04 | **Backend** | Fin por victoria | Palabra `"SOL"`, acertar `'S'`, `'O'`, `'L'` | `EstadoJuego == GANADA`, puntaje calculado y `palabraSecreta == "SOL"`. |
| `CP-11` | US-04 | **Backend** | Fin por derrota | Palabra `"SOL"`, fallar hasta `0` intentos | `EstadoJuego == PERDIDA` y `palabraSecreta == "SOL"`. |
| `CP-12` | US-06 | **Backend** | Niveles de dificultad | Configurar `FACIL`, `MEDIA` y `DIFICIL` | Intentos máximos asignados en `10`, `7` (defecto) y `5`. |
| `CP-13` | US-06 | **Backend** | Dificultad nula/inválida | Pasar `null` o validar rango en servicio | Mantiene dificultad vigente o rechaza sin estado corrupto. |
| `CP-14` | US-05 | Frontend | Avance de dibujo ASCII | Iniciar en Difícil (`5`) y fallar `1` letra | Avanza de horca vacía a cabeza dibujada. |
| `CP-15` | US-05 | Frontend | Figura completa en derrota | Llegar a `0` intentos restantes | Renderiza el ahorcado completo. |
| `CP-16` | US-07 | **Backend** | Carga limpia de diccionario | `palabras.txt` con `FACIL;CASA`, vacías y `#` | Carga entradas válidas ignorando vacías y comentarios. |
| `CP-17` | US-07 | **Backend** | Filtrado por dificultad | Iniciar partida en `FACIL` vs `DIFICIL` | Elige exclusivamente palabras de la dificultad activa. |
| `CP-18` | US-07 | **Backend** | Respaldo en `resources` | `palabras.txt` ausente en `AHORCADO_DATA_DIR` | Carga automáticamente `classpath:palabras.txt` sin error. |
| `CP-19` | US-08 | **Backend** | Normalización activada | Normalización `ON`, palabra `"ÁRBOL"`, letra `'A'` | Retorna `ACIERTO` y revela `Á _ _ _ _`. |
| `CP-20` | US-08 | **Backend** | Normalización desactivada | Normalización `OFF`, palabra `"ÁRBOL"`, letra `'A'` | Retorna `FALLO` y resta `1` intento. |
| `CP-21` | US-09 | **Backend** | Persistencia en CSV | Ganar partida y guardar con `"Jugador1"` | Agrega fila en `puntuaciones.csv` con puntaje calculado. |
| `CP-22` | US-09 | **Backend** | Ordenamiento Top 10 | `puntuaciones.csv` con 12 registros | Retorna exactamente 10 ordenados descendentemente por puntos. |
| `CP-23` | US-09 | **Backend** | Top 10 sin archivo previo | Consultar Top 10 sin `puntuaciones.csv` | Retorna lista vacía controlada sin lanzar excepción. |
| `CP-24` | US-10 | Frontend | Despliegue de Ayuda | Seleccionar `Ayuda` en menú | Imprime reglas, dificultades y ejemplo. |
| `CP-25` | US-10 | Frontend | Retorno desde Ayuda | Confirmar salida de Ayuda | Regresa al menú principal sin alterar estado. |
| `CP-26` | US-11 | **Backend** | Reproducibilidad con semilla | Configurar semilla `42` en dos partidas | Ambas partidas seleccionan exactamente la misma palabra. |
| `CP-27` | US-11 | **Backend** | Modo aleatorio estándar | Configurar semilla `null` | Genera selección estándar no fijada. |

---

## 6. Estándares de Calidad y Criterios de Aceptación Técnica

1. **Disciplina TDD (Rojo $\rightarrow$ Verde $\rightarrow$ Refactor):** Cada historia debe registrar primero el commit `test(us-XX): ...` con las pruebas JUnit 5 fallando y posteriormente el commit `feat(us-XX): ...` con la implementación que las hace pasar.
2. **Compilación y Verificación Maven:** `mvn -B verify` ejecutado desde la raíz del proyecto debe finalizar con `BUILD SUCCESS` bajo **JDK 17**.
3. **Cobertura de Código:** **JaCoCo** exige un mínimo del **70 % de cobertura** tanto en `backend` como en `frontend`.
4. **Análisis Estático:**
   * **Checkstyle:** Sangría de `4` espacios, llaves `{}` obligatorias en todos los bloques, longitud máxima de `120` caracteres por línea y prohibición de importaciones con comodín (`import ...*;`).
   * **SpotBugs:** Cero hallazgos críticos o de alta severidad.

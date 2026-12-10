# Guía de Ejecución y Uso — Juego del Ahorcado

> [← Volver al Mapa General del Proyecto (`README.md`)](../README.md) · [Guía de Pruebas](guia-pruebas.md) · [Guía de Docker y DevOps](guia-docker.md)

Esta guía describe paso a paso cómo compilar, empaquetar, configurar y ejecutar localmente el **Juego del Ahorcado** desde consola en Linux, macOS y Windows.

---

## 1. Requisitos Previos

| Herramienta | Versión mínima | Verificación |
| :--- | :--- | :--- |
| **Java JDK** (Eclipse Temurin / OpenJDK) | **17** (`maven.compiler.release = 17`) | `java -version` |
| **Apache Maven** | **3.9+** | `mvn -version` |
| **Terminal con UTF-8** | Recomendado para acentos (`Á, É, Í, Ó, Ú, Ñ`) | `echo "ÁRBOL Ñ"` |

> **Nota:** El proyecto puede compilarse con JDK 17, 21 o superior porque `pom.xml` configura `<maven.compiler.release>17</maven.compiler.release>`.

---

## 2. Compilación y Empaquetado del JAR Ejecutable

El repositorio utiliza un **reactor Maven multimódulo** (`backend` + `frontend`). El plugin `maven-shade-plugin` en `frontend/pom.xml` empaqueta ambos módulos junto con el descriptor SPI `META-INF/services/app.dtos.ServicioJuego` y el punto de entrada `ahorcado.frontend.app.bootstrap.App` dentro de un único *fat-JAR* autocontenido: `frontend/target/ahorcado.jar`.

Desde la raíz del repositorio:

```bash
# Opción A (recomendada): compila, ejecuta las 154 pruebas, verifica cobertura/estilo y genera ahorcado.jar
mvn -B clean verify

# Opción B (solo empaquetado rápido sin repetir pruebas)
mvn -B clean package -DskipTests
```

Al finalizar con `BUILD SUCCESS`, el programa ejecutable queda generado en:

```text
frontend/target/ahorcado.jar
```

---

## 3. Ejecución Local en Consola

### 3.1 Ejecución estándar (directorio de datos por defecto `data/`)

```bash
java -Dfile.encoding=UTF-8 -jar frontend/target/ahorcado.jar
```

Si la variable de entorno `AHORCADO_DATA_DIR` no está definida, el backend utiliza automáticamente la carpeta relativa `data/`:
* Si existe `data/palabras.txt`, carga el diccionario externo.
* Si no existe, utiliza el diccionario embebido en `classpath:palabras.txt` (`40` líneas con palabras `FACIL`, `MEDIA` y `DIFICIL`).
* Las puntuaciones guardadas se almacenan en `data/puntuaciones.csv`.

### 3.2 Ejecución con directorio de datos personalizado (`AHORCADO_DATA_DIR`)

Puedes aislar tu diccionario y tus récords en cualquier carpeta definiendo la variable de entorno `AHORCADO_DATA_DIR`:

**Linux / macOS (bash/zsh):**
```bash
mkdir -p ./mi-carpeta-datos
AHORCADO_DATA_DIR="$(pwd)/mi-carpeta-datos" java -Dfile.encoding=UTF-8 -jar frontend/target/ahorcado.jar
```

**Windows (PowerShell):**
```powershell
New-Item -ItemType Directory -Force -Path ".\mi-carpeta-datos" | Out-Null
$env:AHORCADO_DATA_DIR = (Resolve-Path ".\mi-carpeta-datos").Path
java -Dfile.encoding=UTF-8 -jar frontend\target\ahorcado.jar
```

**Windows (CMD):**
```bat
mkdir mi-carpeta-datos
set AHORCADO_DATA_DIR=%CD%\mi-carpeta-datos
java -Dfile.encoding=UTF-8 -jar frontend\target\ahorcado.jar
```

---

## 4. Configuración de Archivos Externos (Sin Base de Datos)

### 4.1 Diccionario externo (`palabras.txt`)

Coloca un archivo UTF-8 llamado `palabras.txt` dentro de `AHORCADO_DATA_DIR` (o `data/`). El formato esperado es `DIFICULTAD;PALABRA`, donde las líneas vacías y los comentarios iniciados con `#` se ignoran:

```text
# Diccionario personalizado (UTF-8)
# Dificultades válidas: FACIL, MEDIA, DIFICIL

FACIL;CASA
FACIL;ÁRBOL
MEDIA;PLANETA
MEDIA;MÚSICA
DIFICIL;ALGORITMO
DIFICIL;PROGRAMACIÓN
```

### 4.2 Tabla de puntuaciones (`puntuaciones.csv`)

El backend crea y actualiza automáticamente `puntuaciones.csv` dentro de `AHORCADO_DATA_DIR` con el encabezado:

```csv
nombre,palabra,dificultad,intentosRestantes,puntos
```

* **Fórmula de cálculo de puntaje (al ganar):**
  $$\text{Puntos} = \text{Math.round}\Big((\text{intentosRestantes} \times 100 + \text{longitudPalabra} \times 20) \times M_{\text{dificultad}}\Big)$$
  donde $M_{\text{FACIL}} = 1.0$, $M_{\text{MEDIA}} = 1.5$ y $M_{\text{DIFICIL}} = 2.0$.
* **Ordenamiento Top 10:** Descendente por `puntos`, con desempate descendente por `intentosRestantes`, limitado a los `10` mejores registros.

---

## 5. Navegación del Menú y Ejemplo de Partida

Al iniciar la aplicación se despliegan las 6 opciones principales:

1. **Nueva partida:** inicia el ciclo interactivo con dibujo ASCII progresivo, máscara de guiones, intentos restantes y letras descartadas.
2. **Dificultad:** cambia entre `Fácil` (`10` intentos), `Media` (`7` intentos, por defecto) y `Difícil` (`5` intentos).
3. **Puntuaciones:** despliega la tabla formateada del Top 10 leído desde `puntuaciones.csv`.
4. **Ayuda:** muestra las reglas del juego, niveles de dificultad, comandos válidos y ejemplo de juego.
5. **Configuración:** permite activar/desactivar la normalización de acentos (`A` ≡ `Á`, preservando `Ñ != N`) y fijar o limpiar la semilla numérica (`Long` / aleatorio) para partidas reproducibles.
6. **Salir:** muestra el mensaje de despedida y finaliza con código `0`.

### Ejemplo completo de una sesión en consola

```text
Juego del Ahorcado v1.0.0 - Equipo 2 - Metodos Agiles - ITC
=== JUEGO DEL AHORCADO ===
1) Nueva partida
2) Dificultad
3) Puntuaciones
4) Ayuda
5) Configuración
6) Salir
Elige una opción: 5

[Configuración]
Normalizar acentos: ACTIVADO
Semilla: Aleatoria
1) Alternar normalización de acentos
2) Configurar semilla reproducible
3) Volver al menú principal
Elige una opción: 2
Escribe un número entero (o deja vacío para aleatorio): 42
Semilla fijada en 42.

=== JUEGO DEL AHORCADO ===
...
Elige una opción: 1

[Nueva partida]
Nueva partida en dificultad Media. La palabra tiene 7 letras.
 +---+
 |   |
     |
     |
     |
     |
=========
Palabra: _ _ _ _ _ _ _
Intentos: 7 / 7
Letras falladas: (ninguna)
Ingresa una letra: a
¡Bien! La letra está en la palabra.
Palabra: _ _ A _ _ _ A
...
¡GANASTE! Adivinaste la palabra PLANETA. Puntaje: 1110.
¿Guardar tu puntuación? (S/N): S
Ingresa tu nombre: César
Puntuación guardada.
```

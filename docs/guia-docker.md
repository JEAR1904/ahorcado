# Guía de Docker y Pipeline DevOps (CI/CD)

> [← Volver al Mapa General del Proyecto (`README.md`)](../README.md) · [Guía de Ejecución](guia-ejecucion.md) · [Guía de Pruebas](guia-pruebas.md)

Esta guía detalla cómo construir, ejecutar y persistir datos del **Juego del Ahorcado** mediante **Docker**, así como el funcionamiento del flujo automatizado **CI/CD** en GitHub Actions y GitHub Container Registry (**GHCR**).

---

## 1. Requisitos Previos

* **Docker Engine** o **Docker Desktop** instalado y en ejecución (`docker --version`).
* Conexión a internet la primera vez para descargar las imágenes base (`maven:3.9-eclipse-temurin-17` y `eclipse-temurin:17-jre-alpine`) o la imagen publicada en GHCR.

---

## 2. Arquitectura del `Dockerfile` Multietapa

El archivo [`Dockerfile`](../Dockerfile) implementa buenas prácticas DevOps de seguridad y ligereza:

1. **Etapa 1 (`build` — `maven:3.9-eclipse-temurin-17`):**
   * Copia los tres POMs (`pom.xml`, `backend/pom.xml`, `frontend/pom.xml`), `config/` y las fuentes de `backend/src` y `frontend/src`.
   * Genera el *fat-JAR* `frontend/target/ahorcado.jar` con el proveedor SPI `META-INF/services/app.dtos.ServicioJuego` y `Main-Class: ahorcado.frontend.app.bootstrap.App`.
2. **Etapa 2 (`runtime` — `eclipse-temurin:17-jre-alpine`):**
   * Incluye únicamente el **JRE 17** sobre Alpine Linux y `/app/ahorcado.jar` (sin JDK ni código fuente).
   * Crea y utiliza un **usuario sin privilegios** (`jugador:juego`) por seguridad.
   * Prepara `/app/data` con el diccionario inicial `palabras.txt` y declara `VOLUME ["/app/data"]`.
   * Define las variables de entorno `AHORCADO_DATA_DIR=/app/data` y `JAVA_OPTS="-Dfile.encoding=UTF-8"`.

---

## 3. Paso a Paso con Docker

### Paso 1: Construir la imagen localmente

Desde la raíz del repositorio:

```bash
docker build -t ahorcado:local .
```

### Paso 2: Ejecutar el juego de forma interactiva

El juego lee desde teclado por entrada estándar, por lo que requiere las banderas `-it` (*interactive + TTY*):

```bash
docker run -it --rm ahorcado:local
```

### Paso 3: Persistir puntuaciones y personalizar diccionario con un volumen

Montar una carpeta local sobre `/app/data` permite conservar `puntuaciones.csv` entre ejecuciones y suministrar un `palabras.txt` propio sin reconstruir la imagen.

> **Nota sobre permisos:** El contenedor se ejecuta como usuario no root `jugador`. Si montas una carpeta del host en Linux/macOS, asegúrate de que el directorio permita escritura (o ejecuta con `--user "$(id -u):$(id -g)"` si es necesario).

**Linux / macOS:**
```bash
mkdir -p ./datos-docker
cp backend/src/main/resources/palabras.txt ./datos-docker/palabras.txt
chmod 777 ./datos-docker

docker run -it --rm \
  -v "$(pwd)/datos-docker:/app/data" \
  ahorcado:local
```

**Windows (PowerShell):**
```powershell
New-Item -ItemType Directory -Force -Path ".\datos-docker" | Out-Null
Copy-Item backend\src\main\resources\palabras.txt .\datos-docker\palabras.txt

docker run -it --rm `
  -v "${PWD}\datos-docker:/app/data" `
  ahorcado:local
```

Al ganar una partida y guardar tu puntuación, se creará `./datos-docker/puntuaciones.csv` en tu máquina y permanecerá disponible en futuras ejecuciones.

### Paso 4: Ejecutar directamente la imagen publicada en GHCR

El pipeline CI/CD publica automáticamente las imágenes en GitHub Container Registry (`ghcr.io/jear1904/ahorcado`):

```bash
# Descargar la última imagen de main
docker pull ghcr.io/jear1904/ahorcado:latest

# Ejecutar de forma interactiva
docker run -it --rm ghcr.io/jear1904/ahorcado:latest

# Ejecutar con volumen persistente local
docker run -it --rm -v "$(pwd)/datos-docker:/app/data" ghcr.io/jear1904/ahorcado:latest
```

### Paso 5: Prueba de humo no interactiva (Smoke Test)

Para comprobar rápidamente que el contenedor arranca, carga el servicio SPI `servicios.JuegoAhorcado`, despliega el menú y termina limpiamente sin requerir TTY:

```bash
printf '6\n' | docker run -i --rm ahorcado:local
```

Debe imprimir el encabezado `Juego del Ahorcado v1.0.0`, las 6 opciones del menú y el mensaje `¡Gracias por jugar! Hasta luego.` con código de salida `0`.

---

## 4. Pipeline DevOps CI/CD (GitHub Actions)

El flujo automatizado en [`.github/workflows/ci-cd.yml`](../.github/workflows/ci-cd.yml) se dispara en `push` a `main`, ramas `feature/**`, etiquetas `v*`, `pull_request` hacia `main` y ejecución manual (`workflow_dispatch`). Consta de **dos jobs encadenados**:

1. **Job 1 — `build-test` (Integración Continua):**
   * Configura **JDK 17 (Eclipse Temurin)** con caché de Maven.
   * Ejecuta `mvn -B verify` (compilación, 154 pruebas JUnit 5, JaCoCo $\ge 70\%$, Checkstyle y SpotBugs).
   * Publica el resumen de cobertura por módulo en `$GITHUB_STEP_SUMMARY`.
   * Sube los artefactos `reportes` (Surefire, JaCoCo, Checkstyle, SpotBugs) y `ahorcado-jar` (`frontend/target/ahorcado.jar`).
2. **Job 2 — `docker` (Entrega Continua — depende de `build-test`):**
   * Configura **Docker Buildx** y genera metadatos/etiquetas (`latest`, nombre de rama, número de PR, SemVer y `sha-<commit>`).
   * Construye la imagen multietapa con caché de GitHub Actions (`type=gha`).
   * En `push` (ramas o tags), publica la imagen en `ghcr.io/jear1904/ahorcado`; en `pull_request`, valida el build localmente con `load: true`.
   * Ejecuta una **prueba de humo real del contenedor** (`printf '6\n' | docker run -i --rm "$IMG" | grep -q "AHORCADO"`).

---

## 5. Solución de Problemas Frecuentes

| Síntoma | Causa probable | Solución |
| :--- | :--- | :--- |
| El juego se cierra inmediatamente con despedida | Se ejecutó sin `-it` en una terminal interactiva | Usa `docker run -it --rm ...` (o `-i` si envías entrada por tubería `\|`). |
| `Permission denied` al guardar `puntuaciones.csv` en un volumen montado | La carpeta del host pertenece a `root` o no da escritura al usuario `jugador` del contenedor | Ajusta permisos del directorio montado (`chmod 777 ./datos-docker`) o agrega `--user "$(id -u):$(id -g)"`. |
| Caracteres con tilde o `Ñ` se ven corruptos en Windows | Consola de Windows sin página de códigos UTF-8 | Ejecuta `chcp 65001` antes de correr `docker run -it`. |

package infraestructura;

import app.dtos.Dificultad;
import app.dtos.Puntuacion;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import servicios.puertos.Repositorio;

/**
 * Adaptador de infraestructura que implementa {@link Repositorio} persistiendo puntuaciones en texto plano
 * UTF-8 en {@code puntuaciones.csv} dentro de {@code AHORCADO_DATA_DIR} (o {@code data/} por defecto) (US-09).
 */
public final class RepositorioPuntuacionesCsv implements Repositorio<Puntuacion, Integer> {

    /** Nombre estandar del archivo CSV de puntuaciones. */
    public static final String NOMBRE_ARCHIVO = "puntuaciones.csv";

    /** Encabezado obligatorio definido en ERS §3.3. */
    public static final String ENCABEZADO_CSV = "nombre,palabra,dificultad,intentosRestantes,puntos";

    private static final char BOM_UTF8 = '\uFEFF';
    private static final int COLUMNAS_CSV = 5;

    private final DirectorioDatosResolver resolvedor;

    /**
     * Crea el repositorio resolviendo {@code AHORCADO_DATA_DIR} (o {@code data/}).
     */
    public RepositorioPuntuacionesCsv() {
        this(new DirectorioDatosResolver());
    }

    /**
     * Crea el repositorio apuntando a un directorio de datos especifico.
     *
     * @param directorioDatos directorio donde se almacenara {@code puntuaciones.csv} (no nulo)
     * @throws IllegalArgumentException si {@code directorioDatos} es nulo
     */
    public RepositorioPuntuacionesCsv(Path directorioDatos) {
        this(DirectorioDatosResolver.conDirectorioFijo(directorioDatos));
    }

    /**
     * Crea el repositorio usando un resolvedor de directorio de datos inyectable.
     *
     * @param resolvedor resolvedor de rutas de datos (no nulo)
     * @throws IllegalArgumentException si {@code resolvedor} es nulo
     */
    public RepositorioPuntuacionesCsv(DirectorioDatosResolver resolvedor) {
        if (resolvedor == null) {
            throw new IllegalArgumentException("resolvedor no puede ser nulo");
        }
        this.resolvedor = resolvedor;
    }

    @Override
    public Puntuacion guardar(Puntuacion entidad) throws IOException {
        if (entidad == null) {
            throw new IllegalArgumentException("La puntuacion a guardar no puede ser nula");
        }
        Puntuacion sanitizada = sanitizarRegistro(entidad);
        Path archivo = resolvedor.resolverArchivo(NOMBRE_ARCHIVO);
        asegurarDirectorioPadre(archivo);
        boolean crearConEncabezado = !Files.exists(archivo) || Files.size(archivo) == 0;
        if (crearConEncabezado) {
            try (BufferedWriter escritor = Files.newBufferedWriter(
                    archivo,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING)) {
                escritor.write(ENCABEZADO_CSV);
                escritor.newLine();
                escritor.write(formatearFila(sanitizada));
                escritor.newLine();
            }
            return sanitizada;
        }
        boolean necesitaSaltoPrevio = !terminaEnSaltoDeLinea(archivo);
        try (BufferedWriter escritor = Files.newBufferedWriter(
                archivo,
                StandardCharsets.UTF_8,
                StandardOpenOption.APPEND)) {
            if (necesitaSaltoPrevio) {
                escritor.newLine();
            }
            escritor.write(formatearFila(sanitizada));
            escritor.newLine();
        }
        return sanitizada;
    }

    @Override
    public Optional<Puntuacion> buscarPorId(Integer id) throws IOException {
        int indice = validarIndice(id);
        List<Puntuacion> registros = listarTodos();
        if (indice >= registros.size()) {
            return Optional.empty();
        }
        return Optional.of(registros.get(indice));
    }

    @Override
    public List<Puntuacion> listarTodos() throws IOException {
        Path archivo = resolvedor.resolverArchivo(NOMBRE_ARCHIVO);
        if (!Files.exists(archivo)) {
            return List.of();
        }
        try (BufferedReader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            return parsearLineas(lector);
        }
    }

    @Override
    public Puntuacion actualizar(Integer id, Puntuacion entidad) throws IOException {
        int indice = validarIndice(id);
        if (entidad == null) {
            throw new IllegalArgumentException("La puntuacion actualizada no puede ser nula");
        }
        Puntuacion sanitizada = sanitizarRegistro(entidad);
        List<Puntuacion> registros = new ArrayList<>(listarTodos());
        if (indice >= registros.size()) {
            throw new IllegalArgumentException("No existe una puntuacion en el indice: " + indice);
        }
        registros.set(indice, sanitizada);
        escribirArchivoCompleto(resolvedor.resolverArchivo(NOMBRE_ARCHIVO), registros);
        return sanitizada;
    }

    @Override
    public boolean eliminarPorId(Integer id) throws IOException {
        int indice = validarIndice(id);
        Path archivo = resolvedor.resolverArchivo(NOMBRE_ARCHIVO);
        if (!Files.exists(archivo)) {
            return false;
        }
        List<Puntuacion> registros = new ArrayList<>(listarTodos());
        if (indice >= registros.size()) {
            return false;
        }
        registros.remove(indice);
        escribirArchivoCompleto(archivo, registros);
        return true;
    }

    /**
     * Sanitiza un nombre reemplazando comas y saltos de linea por espacios antes de persistir en CSV.
     *
     * @param nombre texto original ingresado por el jugador
     * @return nombre limpio no vacio apto para CSV
     * @throws IllegalArgumentException si el resultado queda nulo o en blanco
     */
    public static String sanitizarNombre(String nombre) {
        if (nombre == null) {
            throw new IllegalArgumentException("nombre no puede ser nulo ni estar vacio");
        }
        String limpio = nombre
                .replace("\r\n", " ")
                .replace('\r', ' ')
                .replace('\n', ' ')
                .replace(',', ' ')
                .trim();
        if (limpio.isBlank()) {
            throw new IllegalArgumentException("nombre no puede ser nulo ni estar vacio");
        }
        return limpio;
    }

    private static Puntuacion sanitizarRegistro(Puntuacion entidad) {
        String nombreLimpio = sanitizarNombre(entidad.nombre());
        String palabraLimpia = sanitizarNombre(entidad.palabra());
        return new Puntuacion(
                nombreLimpio,
                palabraLimpia,
                entidad.dificultad(),
                entidad.intentosRestantes(),
                entidad.puntos());
    }

    private static void asegurarDirectorioPadre(Path archivo) throws IOException {
        Path directorioPadre = archivo.getParent();
        if (directorioPadre != null) {
            Files.createDirectories(directorioPadre);
        }
    }

    private static boolean terminaEnSaltoDeLinea(Path archivo) throws IOException {
        byte[] bytes = Files.readAllBytes(archivo);
        if (bytes.length == 0) {
            return true;
        }
        byte ultimo = bytes[bytes.length - 1];
        return ultimo == '\n' || ultimo == '\r';
    }

    private static void escribirArchivoCompleto(Path archivo, List<Puntuacion> registros) throws IOException {
        asegurarDirectorioPadre(archivo);
        try (BufferedWriter escritor = Files.newBufferedWriter(
                archivo,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING)) {
            escritor.write(ENCABEZADO_CSV);
            escritor.newLine();
            for (Puntuacion registro : registros) {
                escritor.write(formatearFila(registro));
                escritor.newLine();
            }
        }
    }

    private static String formatearFila(Puntuacion registro) {
        return registro.nombre()
                + ","
                + registro.palabra()
                + ","
                + registro.dificultad().name()
                + ","
                + registro.intentosRestantes()
                + ","
                + registro.puntos();
    }

    private static List<Puntuacion> parsearLineas(BufferedReader lector) throws IOException {
        List<Puntuacion> resultado = new ArrayList<>();
        String linea;
        boolean primeraLinea = true;
        while ((linea = lector.readLine()) != null) {
            if (primeraLinea && !linea.isEmpty() && linea.charAt(0) == BOM_UTF8) {
                linea = linea.substring(1);
            }
            primeraLinea = false;
            parsearLinea(linea).ifPresent(resultado::add);
        }
        return List.copyOf(resultado);
    }

    private static Optional<Puntuacion> parsearLinea(String linea) {
        String limpia = linea.trim();
        if (limpia.isEmpty() || limpia.equalsIgnoreCase(ENCABEZADO_CSV)) {
            return Optional.empty();
        }
        String[] partes = limpia.split(",", -1);
        if (partes.length != COLUMNAS_CSV) {
            return Optional.empty();
        }
        String nombre = partes[0].trim();
        String palabra = partes[1].trim();
        Dificultad dificultad = parsearDificultad(partes[2].trim().toUpperCase(Locale.ROOT));
        Integer intentosRestantes = parsearEnteroNoNegativo(partes[3].trim());
        Integer puntos = parsearEnteroNoNegativo(partes[4].trim());
        if (nombre.isEmpty() || palabra.isEmpty() || dificultad == null
                || intentosRestantes == null || puntos == null) {
            return Optional.empty();
        }
        return Optional.of(new Puntuacion(nombre, palabra, dificultad, intentosRestantes, puntos));
    }

    private static Dificultad parsearDificultad(String texto) {
        for (Dificultad valor : Dificultad.values()) {
            if (valor.name().equals(texto)) {
                return valor;
            }
        }
        return null;
    }

    private static Integer parsearEnteroNoNegativo(String texto) {
        try {
            int valor = Integer.parseInt(texto);
            return (valor >= 0) ? valor : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static int validarIndice(Integer id) {
        if (id == null || id < 0) {
            throw new IllegalArgumentException("El identificador de puntuacion debe ser un entero no negativo");
        }
        return id;
    }
}

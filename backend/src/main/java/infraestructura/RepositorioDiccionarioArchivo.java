package infraestructura;

import dominio.EntradaDiccionario;
import app.dtos.Dificultad;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import servicios.puertos.Repositorio;

/**
 * Adaptador de infraestructura que implementa {@link Repositorio} leyendo el diccionario de palabras
 * desde un archivo UTF-8 ({@code palabras.txt}) ubicado en {@code AHORCADO_DATA_DIR} (o {@code data/})
 * con respaldo automatico al recurso embebido en {@code classpath:palabras.txt} (US-07).
 */
public final class RepositorioDiccionarioArchivo implements Repositorio<EntradaDiccionario, String> {

    /** Nombre estandar del archivo de diccionario externo. */
    public static final String NOMBRE_ARCHIVO = "palabras.txt";

    /** Ruta del recurso embebido en {@code src/main/resources} utilizado como respaldo. */
    public static final String RECURSO_RESPALDO = "palabras.txt";

    private static final char BOM_UTF8 = '\uFEFF';

    private final DirectorioDatosResolver resolvedor;
    private final String recursoRespaldo;

    /**
     * Crea el repositorio resolviendo {@code AHORCADO_DATA_DIR} (o {@code data/}) con respaldo embebido.
     */
    public RepositorioDiccionarioArchivo() {
        this(new DirectorioDatosResolver(), RECURSO_RESPALDO);
    }

    /**
     * Crea el repositorio apuntando a un directorio de datos especifico con respaldo embebido.
     *
     * @param directorioDatos directorio donde se buscara {@code palabras.txt} (no nulo)
     * @throws IllegalArgumentException si {@code directorioDatos} es nulo
     */
    public RepositorioDiccionarioArchivo(Path directorioDatos) {
        this(DirectorioDatosResolver.conDirectorioFijo(directorioDatos), RECURSO_RESPALDO);
    }

    /**
     * Crea el repositorio usando un resolvedor de directorio de datos con respaldo embebido.
     *
     * @param resolvedor resolvedor de rutas de datos (no nulo)
     * @throws IllegalArgumentException si {@code resolvedor} es nulo
     */
    public RepositorioDiccionarioArchivo(DirectorioDatosResolver resolvedor) {
        this(resolvedor, RECURSO_RESPALDO);
    }

    /**
     * Crea el repositorio con resolvedor y nombre de recurso de respaldo personalizados.
     *
     * @param resolvedor resolvedor de rutas de datos (no nulo)
     * @param recursoRespaldo nombre del recurso en classpath usado como respaldo (no nulo ni vacio)
     * @throws IllegalArgumentException si alguno de los parametros es nulo o vacio
     */
    public RepositorioDiccionarioArchivo(DirectorioDatosResolver resolvedor, String recursoRespaldo) {
        if (resolvedor == null) {
            throw new IllegalArgumentException("resolvedor no puede ser nulo");
        }
        if (recursoRespaldo == null || recursoRespaldo.isBlank()) {
            throw new IllegalArgumentException("recursoRespaldo no puede ser nulo ni estar vacio");
        }
        this.resolvedor = resolvedor;
        this.recursoRespaldo = recursoRespaldo.trim();
    }

    @Override
    public EntradaDiccionario guardar(EntradaDiccionario entidad) throws IOException {
        if (entidad == null) {
            throw new IllegalArgumentException("La entrada a guardar no puede ser nula");
        }
        Path archivoExterno = resolvedor.resolverArchivo(NOMBRE_ARCHIVO);
        List<EntradaDiccionario> entradas = leerArchivoExternoSiExiste(archivoExterno);
        entradas.add(entidad);
        escribirArchivoExterno(archivoExterno, entradas);
        return entidad;
    }

    @Override
    public Optional<EntradaDiccionario> buscarPorId(String id) throws IOException {
        String clave = normalizarClave(id);
        return listarTodos().stream()
                .filter(e -> e.palabra().equals(clave))
                .findFirst();
    }

    @Override
    public List<EntradaDiccionario> listarTodos() throws IOException {
        Path archivoExterno = resolvedor.resolverArchivo(NOMBRE_ARCHIVO);
        if (Files.exists(archivoExterno)) {
            try (BufferedReader lector = Files.newBufferedReader(archivoExterno, StandardCharsets.UTF_8)) {
                return parsearLineas(lector);
            }
        }
        return leerDesdeRespaldo();
    }

    @Override
    public EntradaDiccionario actualizar(String id, EntradaDiccionario entidad) throws IOException {
        String clave = normalizarClave(id);
        if (entidad == null) {
            throw new IllegalArgumentException("La entrada actualizada no puede ser nula");
        }
        Path archivoExterno = resolvedor.resolverArchivo(NOMBRE_ARCHIVO);
        List<EntradaDiccionario> entradas = leerArchivoExternoSiExiste(archivoExterno);
        for (int i = 0; i < entradas.size(); i++) {
            if (entradas.get(i).palabra().equals(clave)) {
                entradas.set(i, entidad);
                escribirArchivoExterno(archivoExterno, entradas);
                return entidad;
            }
        }
        throw new IllegalArgumentException("No existe una entrada para la palabra: " + clave);
    }

    @Override
    public boolean eliminarPorId(String id) throws IOException {
        String clave = normalizarClave(id);
        Path archivoExterno = resolvedor.resolverArchivo(NOMBRE_ARCHIVO);
        if (!Files.exists(archivoExterno)) {
            return false;
        }
        List<EntradaDiccionario> entradas = leerArchivoExternoSiExiste(archivoExterno);
        boolean eliminada = entradas.removeIf(e -> e.palabra().equals(clave));
        if (eliminada) {
            escribirArchivoExterno(archivoExterno, entradas);
        }
        return eliminada;
    }

    private List<EntradaDiccionario> leerDesdeRespaldo() throws IOException {
        String rutaRecurso = recursoRespaldo.startsWith("/") ? recursoRespaldo : "/" + recursoRespaldo;
        try (InputStream flujo = RepositorioDiccionarioArchivo.class.getResourceAsStream(rutaRecurso)) {
            if (flujo == null) {
                throw new IOException("No se encontro el diccionario de respaldo en classpath: " + recursoRespaldo);
            }
            try (BufferedReader lector = new BufferedReader(new InputStreamReader(flujo, StandardCharsets.UTF_8))) {
                return parsearLineas(lector);
            }
        }
    }

    private List<EntradaDiccionario> leerArchivoExternoSiExiste(Path archivoExterno) throws IOException {
        if (!Files.exists(archivoExterno)) {
            return new ArrayList<>();
        }
        try (BufferedReader lector = Files.newBufferedReader(archivoExterno, StandardCharsets.UTF_8)) {
            return new ArrayList<>(parsearLineas(lector));
        }
    }

    private static void escribirArchivoExterno(Path archivoExterno, List<EntradaDiccionario> entradas)
            throws IOException {
        Path directorioPadre = archivoExterno.getParent();
        if (directorioPadre != null) {
            Files.createDirectories(directorioPadre);
        }
        try (BufferedWriter escritor = Files.newBufferedWriter(archivoExterno, StandardCharsets.UTF_8)) {
            for (EntradaDiccionario entrada : entradas) {
                escritor.write(entrada.dificultad().name());
                escritor.write(';');
                escritor.write(entrada.palabra());
                escritor.newLine();
            }
        }
    }

    private static List<EntradaDiccionario> parsearLineas(BufferedReader lector) throws IOException {
        List<EntradaDiccionario> resultado = new ArrayList<>();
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

    private static Optional<EntradaDiccionario> parsearLinea(String linea) {
        String limpia = linea.trim();
        if (limpia.isEmpty() || limpia.startsWith("#")) {
            return Optional.empty();
        }
        String[] partes = limpia.split(";", -1);
        if (partes.length != 2) {
            return Optional.empty();
        }
        String dificultadTexto = partes[0].trim().toUpperCase(Locale.ROOT);
        String palabraTexto = partes[1].trim();
        if (dificultadTexto.isEmpty() || palabraTexto.isEmpty()) {
            return Optional.empty();
        }
        Dificultad dificultad = parsearDificultad(dificultadTexto);
        if (dificultad == null) {
            return Optional.empty();
        }
        return Optional.of(new EntradaDiccionario(dificultad, palabraTexto));
    }

    private static Dificultad parsearDificultad(String texto) {
        for (Dificultad valor : Dificultad.values()) {
            if (valor.name().equals(texto)) {
                return valor;
            }
        }
        return null;
    }

    private static String normalizarClave(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El identificador de palabra no puede ser nulo ni vacio");
        }
        return id.trim().toUpperCase(Locale.ROOT);
    }
}

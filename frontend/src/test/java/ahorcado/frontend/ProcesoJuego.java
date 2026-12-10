package ahorcado.frontend;

import ahorcado.frontend.app.bootstrap.App;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Ejecuta el juego completo ({@code ahorcado.frontend.app.bootstrap.App}) en un proceso Java separado,
 * igual que en produccion: frontend + backend real descubierto por SPI, con la variable
 * de entorno {@code AHORCADO_DATA_DIR} apuntando a una carpeta de datos de prueba.
 */
final class ProcesoJuego {

    /** Variable de entorno que usa el backend para ubicar palabras.txt y puntuaciones.csv. */
    static final String VARIABLE_DATOS = "AHORCADO_DATA_DIR";

    private static final long TIEMPO_MAXIMO_SEGUNDOS = 60;

    private ProcesoJuego() {
    }

    /**
     * Resultado de una ejecucion del juego.
     *
     * @param codigoSalida codigo con el que termino el proceso
     * @param salida todo lo que el juego imprimio en consola
     */
    record Resultado(int codigoSalida, String salida) {
    }

    /**
     * Arranca el juego, le "escribe" la entrada indicada y espera a que termine.
     *
     * @param directorioDatos carpeta que recibira el backend en AHORCADO_DATA_DIR
     * @param entrada lineas que escribe el jugador (separadas por salto de linea)
     * @return codigo de salida y texto impreso
     * @throws IOException si no se pudo arrancar el proceso
     * @throws InterruptedException si se interrumpe la espera
     */
    static Resultado ejecutar(Path directorioDatos, String entrada) throws IOException, InterruptedException {
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        String classpath = System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"));
        ProcessBuilder constructor = new ProcessBuilder(List.of(java,
                "-Dfile.encoding=UTF-8", "-Dsun.stdout.encoding=UTF-8", "-Dstdout.encoding=UTF-8",
                "-cp", classpath, App.class.getName()));
        constructor.environment().put(VARIABLE_DATOS, directorioDatos.toAbsolutePath().toString());
        constructor.redirectErrorStream(true);
        Process proceso = constructor.start();
        try (OutputStream teclado = proceso.getOutputStream()) {
            teclado.write(entrada.getBytes(StandardCharsets.UTF_8));
        }
        byte[] impreso;
        try (InputStream pantalla = proceso.getInputStream()) {
            impreso = pantalla.readAllBytes();
        }
        if (!proceso.waitFor(TIEMPO_MAXIMO_SEGUNDOS, TimeUnit.SECONDS)) {
            proceso.destroyForcibly();
            throw new AssertionError("El juego no termino en " + TIEMPO_MAXIMO_SEGUNDOS + " segundos");
        }
        return new Resultado(proceso.exitValue(), new String(impreso, StandardCharsets.UTF_8));
    }

    /**
     * Une lineas de entrada como si el jugador presionara Enter despues de cada una.
     *
     * @param lineas lo que escribe el jugador
     * @return texto de entrada
     */
    static String teclear(String... lineas) {
        return String.join("\n", lineas) + "\n";
    }
}

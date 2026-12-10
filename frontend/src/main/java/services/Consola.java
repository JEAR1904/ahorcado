package services;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * Entrada y salida de texto compartida por todas las pantallas.
 */
public final class Consola {

    private final BufferedReader entrada;
    private final PrintStream salida;

    /**
     * Crea la consola.
     *
     * @param entrada de donde se lee (System.in en el juego real)
     * @param salida donde se escribe (System.out en el juego real)
     */
    public Consola(InputStream entrada, PrintStream salida) {
        this.entrada = new BufferedReader(new InputStreamReader(
                Objects.requireNonNull(entrada, "entrada"), StandardCharsets.UTF_8));
        this.salida = Objects.requireNonNull(salida, "salida");
    }

    /**
     * Lee una linea escrita por el jugador.
     *
     * @return la linea, o {@code null} si ya no hay entrada
     */
    public String leerLinea() {
        try {
            return entrada.readLine();
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * Muestra una pregunta (sin salto de linea) y lee la respuesta.
     *
     * @param pregunta texto a mostrar
     * @return la respuesta, o {@code null} si ya no hay entrada
     */
    public String preguntar(String pregunta) {
        salida.print(pregunta);
        return leerLinea();
    }

    /**
     * Imprime un texto tal cual.
     *
     * @param texto texto a imprimir
     */
    public void imprimir(String texto) {
        salida.print(texto);
    }

    /**
     * Imprime un texto y un salto de linea.
     *
     * @param texto texto a imprimir
     */
    public void linea(String texto) {
        salida.println(texto);
    }

    /** Imprime una linea en blanco. */
    public void linea() {
        salida.println();
    }
}

package ahorcado.frontend;

import services.Consola;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Ayuda para las pruebas: simula lo que escribe el jugador y captura la pantalla.
 */
final class Pantallas {

    private final ByteArrayOutputStream capturada = new ByteArrayOutputStream();
    private final Consola consola;

    /**
     * Crea una consola de prueba.
     *
     * @param entradaSimulada lo que "escribe" el jugador, una linea por respuesta
     */
    Pantallas(String entradaSimulada) {
        consola = new Consola(
                new ByteArrayInputStream(entradaSimulada.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(capturada, true, StandardCharsets.UTF_8));
    }

    Consola consola() {
        return consola;
    }

    String salida() {
        return capturada.toString(StandardCharsets.UTF_8);
    }

    static int contar(String texto, String buscado) {
        int total = 0;
        int indice = texto.indexOf(buscado);
        while (indice >= 0) {
            total++;
            indice = texto.indexOf(buscado, indice + buscado.length());
        }
        return total;
    }
}

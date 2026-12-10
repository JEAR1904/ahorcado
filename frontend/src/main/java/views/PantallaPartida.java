package views;

import services.Consola;
import resources.DibujoAhorcado;
import resources.MensajesPartida;
import app.dtos.EstadoJuego;
import app.dtos.ServicioJuego;
import app.dtos.VistaPartida;
import java.util.Objects;
import java.util.StringJoiner;

/**
 * Pantalla de juego: dibujo, palabra, intentos y letras usadas (US-02 a US-05).
 */
public final class PantallaPartida {

    private final Consola consola;
    private final ServicioJuego servicio;

    /**
     * Crea la pantalla.
     *
     * @param consola entrada y salida
     * @param servicio logica del juego
     */
    public PantallaPartida(Consola consola, ServicioJuego servicio) {
        this.consola = Objects.requireNonNull(consola, "consola");
        this.servicio = Objects.requireNonNull(servicio, "servicio");
    }

    /** Juega una partida completa hasta ganar, perder o terminar la entrada. */
    public void jugar() {
        VistaPartida vista = servicio.nuevaPartida();
        consola.linea("Nueva partida en dificultad " + vista.dificultad().getNombre()
                + ". La palabra tiene " + vista.progreso().replace(" ", "").length() + " letras.");
        while (!vista.terminada()) {
            mostrarEstado(vista);
            String letra = consola.preguntar("Escribe una letra: ");
            if (letra == null) {
                return;
            }
            consola.linea(MensajesPartida.deResultado(servicio.intentarLetra(letra)));
            vista = servicio.vistaActual();
        }
        mostrarEstado(vista);
        consola.linea(MensajesPartida.deFin(vista));
        if (vista.estado() == EstadoJuego.GANADA) {
            new PantallaPuntuaciones(consola, servicio).ofrecerGuardar();
        }
    }

    private void mostrarEstado(VistaPartida vista) {
        consola.linea();
        consola.imprimir(DibujoAhorcado.dibujar(vista.fallos(), vista.intentosMaximos()));
        consola.linea("Palabra: " + vista.progreso());
        consola.linea("Intentos: " + vista.intentosRestantes() + " / " + vista.intentosMaximos());
        consola.linea("Letras usadas: " + letrasUsadas(vista));
    }

    /**
     * Letras usadas separadas por coma.
     *
     * @param vista estado de la partida
     * @return por ejemplo "A, E, C", o "(ninguna)"
     */
    static String letrasUsadas(VistaPartida vista) {
        if (vista.letrasUsadas().isEmpty()) {
            return "(ninguna)";
        }
        StringJoiner texto = new StringJoiner(", ");
        for (Character letra : vista.letrasUsadas()) {
            texto.add(String.valueOf(letra));
        }
        return texto.toString();
    }
}

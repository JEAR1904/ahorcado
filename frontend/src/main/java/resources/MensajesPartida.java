package resources;

import app.dtos.ResultadoIntento;
import app.dtos.VistaPartida;

/**
 * Textos que ve el jugador durante y al final de la partida (US-04, tarea #22).
 */
public final class MensajesPartida {

    private MensajesPartida() {
    }

    /**
     * Mensaje para el resultado de una letra.
     *
     * @param resultado respuesta del backend
     * @return texto para el jugador
     */
    public static String deResultado(ResultadoIntento resultado) {
        switch (resultado) {
            case ACIERTO:
                return "¡Bien! La letra está en la palabra.";
            case FALLO:
                return "La letra no está. Pierdes un intento.";
            case REPETIDA:
                return "Ya usaste esa letra. Prueba con otra.";
            case INVALIDA:
                return "Entrada no válida: escribe una sola letra (A-Z).";
            default:
                return "La partida ya terminó.";
        }
    }

    /**
     * Mensaje de victoria o derrota.
     *
     * @param vista estado final de la partida
     * @return texto para el jugador
     */
    public static String deFin(VistaPartida vista) {
        switch (vista.estado()) {
            case GANADA:
                return "¡GANASTE! Adivinaste la palabra " + vista.palabraSecreta()
                        + " con " + vista.fallos() + " fallo(s).";
            case PERDIDA:
                return "PERDISTE. Te quedaste sin intentos. La palabra era " + vista.palabraSecreta() + ".";
            default:
                return "La partida sigue en curso.";
        }
    }
}


package app.dtos;

/**
 * Estado del ciclo de vida de una partida (US-04).
 */
public enum EstadoJuego {
    /** La partida esta activa y el jugador puede proponer letras. */
    EN_CURSO,
    /** El jugador descubrio todas las letras antes de agotar los intentos. */
    GANADA,
    /** El jugador agoto todos sus intentos sin descubrir la palabra. */
    PERDIDA
}


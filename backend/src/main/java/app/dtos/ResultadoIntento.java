package app.dtos;

/**
 * Respuesta del back a una letra propuesta (US-03).
 *
 * <p>El back solo informa el resultado; el front decide el mensaje que muestra.</p>
 */
public enum ResultadoIntento {
    /** La letra esta en la palabra y se revelo. No resta intentos. */
    ACIERTO,
    /** La letra no esta en la palabra. Resta un intento. */
    FALLO,
    /** La letra ya se habia usado. No resta intentos. */
    REPETIDA,
    /** La entrada no es una sola letra valida (A-Z). No resta intentos. */
    INVALIDA,
    /** La partida ya termino; no se aceptan mas letras. */
    PARTIDA_TERMINADA
}

package app.dtos;

import java.util.List;

/**
 * Instantanea inmutable del estado observable de la partida (US-02, US-03, US-04, US-05).
 *
 * @param progreso palabra con guiones y letras reveladas separadas por espacio, ej. {@code "C A _ A"} (US-02)
 * @param intentosRestantes intentos que le quedan al jugador
 * @param intentosMaximos intentos totales segun la dificultad (10, 7 o 5)
 * @param aciertos cantidad de posiciones reveladas en la palabra secreta (inicia en 0)
 * @param letrasUsadas todas las letras propuestas validas, en el orden en que se intentaron
 * @param letrasFalladas letras descartadas que no pertenecen a la palabra secreta (US-03)
 * @param estado EN_CURSO, GANADA o PERDIDA (US-04)
 * @param dificultad dificultad activa de la partida (US-06)
 * @param palabraSecreta palabra completa; siempre cadena vacia mientras {@code estado == EN_CURSO}
 * @param puntaje puntaje calculado por el backend al ganar ({@code 0} en {@code EN_CURSO} o {@code PERDIDA})
 */
public record VistaPartida(
        String progreso,
        int intentosRestantes,
        int intentosMaximos,
        int aciertos,
        List<Character> letrasUsadas,
        List<Character> letrasFalladas,
        EstadoJuego estado,
        Dificultad dificultad,
        String palabraSecreta,
        int puntaje) {

    /**
     * Valida invariantes del DTO, crea copias inmutables de las listas y garantiza
     * el ocultamiento de {@code palabraSecreta} mientras la partida esta {@code EN_CURSO}.
     */
    public VistaPartida {
        validarNoNulo(progreso, "progreso");
        validarNoNulo(estado, "estado");
        validarNoNulo(dificultad, "dificultad");
        validarNoNulo(letrasUsadas, "letrasUsadas");
        validarNoNulo(letrasFalladas, "letrasFalladas");
        if (intentosMaximos <= 0) {
            throw new IllegalArgumentException("intentosMaximos debe ser mayor que cero");
        }
        if (intentosRestantes < 0 || intentosRestantes > intentosMaximos) {
            throw new IllegalArgumentException("intentosRestantes fuera de rango valido");
        }
        if (aciertos < 0) {
            throw new IllegalArgumentException("aciertos no puede ser negativo");
        }
        if (puntaje < 0) {
            throw new IllegalArgumentException("puntaje no puede ser negativo");
        }
        letrasUsadas = List.copyOf(letrasUsadas);
        letrasFalladas = List.copyOf(letrasFalladas);
        if (estado == EstadoJuego.EN_CURSO || palabraSecreta == null) {
            palabraSecreta = "";
        }
    }

    private static void validarNoNulo(Object valor, String nombre) {
        if (valor == null) {
            throw new IllegalArgumentException(nombre + " no puede ser nulo");
        }
    }

    /**
     * Fallos cometidos; el frontend lo usa para avanzar el dibujo ASCII (US-05).
     *
     * @return intentos maximos menos intentos restantes
     */
    public int fallos() {
        return intentosMaximos - intentosRestantes;
    }

    /**
     * Indica si la partida ya concluyo.
     *
     * @return {@code true} en {@code GANADA} o {@code PERDIDA}
     */
    public boolean terminada() {
        return estado != EstadoJuego.EN_CURSO;
    }
}


package dominio;

import app.dtos.Dificultad;
import app.dtos.EstadoJuego;
import app.dtos.VistaPartida;
import java.util.ArrayList;
import java.util.List;

/**
 * Estado inmutable de una partida del juego del Ahorcado (US-02, US-03, US-04, US-08).
 *
 * @param palabraOculta entidad de palabra secreta y mascara actual
 * @param dificultad dificultad activa con la que inicio la partida
 * @param intentosRestantes intentos restantes del jugador
 * @param letrasUsadas historial inmutable de letras propuestas validas
 * @param letrasFalladas historial inmutable de letras descartadas
 * @param estado estado del ciclo de vida ({@code EN_CURSO}, {@code GANADA} o {@code PERDIDA})
 * @param puntaje puntaje acumulado (0 mientras la partida no este ganada)
 */
public record EstadoPartida(
        PalabraOculta palabraOculta,
        Dificultad dificultad,
        int intentosRestantes,
        List<Character> letrasUsadas,
        List<Character> letrasFalladas,
        EstadoJuego estado,
        int puntaje) {

    /**
     * Valida invariantes del estado de partida y protege las colecciones mediante copias inmutables.
     */
    public EstadoPartida {
        validarNoNulo(palabraOculta, "palabraOculta");
        validarNoNulo(dificultad, "dificultad");
        validarNoNulo(letrasUsadas, "letrasUsadas");
        validarNoNulo(letrasFalladas, "letrasFalladas");
        validarNoNulo(estado, "estado");
        if (intentosRestantes < 0 || intentosRestantes > dificultad.getIntentos()) {
            throw new IllegalArgumentException("intentosRestantes fuera de rango para la dificultad");
        }
        if (puntaje < 0) {
            throw new IllegalArgumentException("puntaje no puede ser negativo");
        }
        letrasUsadas = List.copyOf(letrasUsadas);
        letrasFalladas = List.copyOf(letrasFalladas);
    }

    /**
     * Crea una partida nueva limpia en estado {@link EstadoJuego#EN_CURSO} con todos los intentos
     * correspondientes a la dificultad, cero aciertos y sin letras usadas.
     *
     * @param palabraOculta palabra secreta seleccionada (no nula)
     * @param dificultad dificultad activa (no nula)
     * @return nuevo estado de partida inicializado
     * @throws IllegalArgumentException si {@code palabraOculta} o {@code dificultad} son nulos
     */
    public static EstadoPartida iniciar(PalabraOculta palabraOculta, Dificultad dificultad) {
        validarNoNulo(dificultad, "dificultad");
        return new EstadoPartida(
                palabraOculta,
                dificultad,
                dificultad.getIntentos(),
                List.of(),
                List.of(),
                EstadoJuego.EN_CURSO,
                0);
    }

    /**
     * Verifica si una letra ya fue intentada previamente en la partida (comparacion exacta
     * insensible a mayusculas).
     *
     * @param letra caracter a comprobar
     * @return {@code true} si la letra ya figura en {@code letrasUsadas}
     */
    public boolean yaFueUsada(char letra) {
        return yaFueUsada(letra, false);
    }

    /**
     * Verifica si una letra (o su equivalente canonico al normalizar acentos) ya fue intentada (US-08).
     *
     * @param letra caracter a comprobar
     * @param normalizarAcentos {@code true} para comparar equivalencia de vocales acentuadas
     * @return {@code true} si ya existe una letra equivalente en {@code letrasUsadas}
     */
    public boolean yaFueUsada(char letra, boolean normalizarAcentos) {
        for (Character usada : letrasUsadas) {
            if (NormalizadorAcentos.sonEquivalentes(usada, letra, normalizarAcentos)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Registra un acierto revelando todas las posiciones coincidentes exactas de la letra
     * sin descontar intentos.
     *
     * @param letra caracter acertado
     * @return nuevo estado inmutable con la mascara y el historial actualizados
     * @throws IllegalStateException si la partida no se encuentra {@link EstadoJuego#EN_CURSO}
     */
    public EstadoPartida registrarAcierto(char letra) {
        return registrarAcierto(letra, false);
    }

    /**
     * Registra un acierto revelando todas las posiciones coincidentes de la letra segun
     * la configuracion de normalizacion de acentos vigente, sin descontar intentos (US-03, US-08).
     *
     * @param letra caracter acertado
     * @param normalizarAcentos {@code true} para equiparar vocales acentuadas con su vocal base
     * @return nuevo estado inmutable con la mascara y el historial actualizados
     * @throws IllegalStateException si la partida no se encuentra {@link EstadoJuego#EN_CURSO}
     */
    public EstadoPartida registrarAcierto(char letra, boolean normalizarAcentos) {
        validarEnCurso();
        char letraMayuscula = Character.toUpperCase(letra);
        PalabraOculta palabraActualizada = palabraOculta.revelarLetra(letraMayuscula, normalizarAcentos);
        List<Character> nuevasUsadas = agregarCaracter(letrasUsadas, letraMayuscula);
        return new EstadoPartida(
                palabraActualizada,
                dificultad,
                intentosRestantes,
                nuevasUsadas,
                letrasFalladas,
                estado,
                puntaje);
    }

    /**
     * Registra un fallo agregando la letra a usadas y descartadas y decrementando en 1 los intentos restantes.
     *
     * @param letra caracter fallado
     * @return nuevo estado inmutable con los intentos decrementados y el descarte registrado
     * @throws IllegalStateException si la partida no se encuentra {@link EstadoJuego#EN_CURSO}
     */
    public EstadoPartida registrarFallo(char letra) {
        validarEnCurso();
        char letraMayuscula = Character.toUpperCase(letra);
        int nuevosIntentos = Math.max(0, intentosRestantes - 1);
        List<Character> nuevasUsadas = agregarCaracter(letrasUsadas, letraMayuscula);
        List<Character> nuevasFalladas = agregarCaracter(letrasFalladas, letraMayuscula);
        return new EstadoPartida(
                palabraOculta,
                dificultad,
                nuevosIntentos,
                nuevasUsadas,
                nuevasFalladas,
                estado,
                puntaje);
    }

    /**
     * Evalua las reglas de transicion automatica de fin de partida (US-04):
     * transiciona a {@link EstadoJuego#GANADA} (calculando el puntaje) cuando todas las letras
     * fueron descubiertas con {@code intentosRestantes >= 1}, o a {@link EstadoJuego#PERDIDA}
     * cuando los intentos restantes llegan a {@code 0}.
     *
     * @return nuevo estado finalizado o {@code this} si la partida continua en curso o ya termino
     */
    public EstadoPartida evaluarFin() {
        if (estado != EstadoJuego.EN_CURSO) {
            return this;
        }
        if (palabraOculta.estaCompleta() && intentosRestantes >= 1) {
            int puntosCalculados = CalculadoraPuntaje.calcular(
                    intentosRestantes, palabraOculta.longitudLetras(), dificultad);
            return new EstadoPartida(
                    palabraOculta,
                    dificultad,
                    intentosRestantes,
                    letrasUsadas,
                    letrasFalladas,
                    EstadoJuego.GANADA,
                    puntosCalculados);
        }
        if (intentosRestantes == 0) {
            return new EstadoPartida(
                    palabraOculta,
                    dificultad,
                    0,
                    letrasUsadas,
                    letrasFalladas,
                    EstadoJuego.PERDIDA,
                    0);
        }
        return this;
    }

    /**
     * Proyecta el estado de dominio al DTO inmutable {@link VistaPartida}, manteniendo
     * {@code palabraSecreta} vacia mientras el estado sea {@link EstadoJuego#EN_CURSO}.
     *
     * @return instantanea observable para el consumidor
     */
    public VistaPartida aVistaPartida() {
        String palabraVisible = (estado == EstadoJuego.EN_CURSO) ? "" : palabraOculta.textoOriginal();
        return new VistaPartida(
                palabraOculta.progreso(),
                intentosRestantes,
                dificultad.getIntentos(),
                palabraOculta.aciertos(),
                letrasUsadas,
                letrasFalladas,
                estado,
                dificultad,
                palabraVisible,
                puntaje);
    }

    private void validarEnCurso() {
        if (estado != EstadoJuego.EN_CURSO) {
            throw new IllegalStateException("No se pueden registrar intentos cuando la partida ya termino");
        }
    }

    private static List<Character> agregarCaracter(List<Character> origen, char letra) {
        List<Character> copia = new ArrayList<>(origen);
        copia.add(letra);
        return List.copyOf(copia);
    }

    private static void validarNoNulo(Object valor, String nombre) {
        if (valor == null) {
            throw new IllegalArgumentException(nombre + " no puede ser nulo");
        }
    }
}

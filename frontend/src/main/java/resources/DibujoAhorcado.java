package resources;

/**
 * Dibujo ASCII del ahorcado que avanza con los fallos (US-05).
 *
 * <p>El dibujo tiene 7 etapas: 0 = solo la horca, 6 = muñeco completo.
 * Como cada dificultad tiene distintos intentos (10, 7 o 5), los fallos se
 * reparten proporcionalmente entre las 6 partes del cuerpo.</p>
 */
public final class DibujoAhorcado {

    /** Numero de partes del cuerpo: cabeza, torso, 2 brazos y 2 piernas. */
    public static final int PARTES = 6;

    private DibujoAhorcado() {
    }

    /**
     * Calcula cuantas partes del cuerpo se dibujan.
     *
     * @param fallos fallos cometidos
     * @param maximos intentos maximos de la dificultad
     * @return etapa de 0 (sin fallos) a 6 (sin intentos)
     */
    public static int etapa(int fallos, int maximos) {
        if (maximos <= 0) {
            throw new IllegalArgumentException("Los intentos maximos deben ser mayores que cero");
        }
        int acotados = Math.max(0, Math.min(fallos, maximos));
        if (acotados == 0) {
            return 0;
        }
        if (acotados == maximos) {
            return PARTES;
        }
        // Redondeo al entero mas cercano: en Dificil (5) el primer fallo dibuja solo la cabeza (CP-14).
        // Siempre se dibuja al menos la cabeza y el muñeco solo se completa sin intentos (CP-15).
        int proporcional = (2 * acotados * PARTES + maximos) / (2 * maximos);
        return Math.max(1, Math.min(PARTES - 1, proporcional));
    }

    /**
     * Dibuja la horca con las partes que correspondan a los fallos.
     *
     * @param fallos fallos cometidos
     * @param maximos intentos maximos de la dificultad
     * @return dibujo de 7 lineas
     */
    public static String dibujar(int fallos, int maximos) {
        int etapa = etapa(fallos, maximos);
        String cabeza = etapa >= 1 ? "O" : " ";
        String torso = etapa >= 2 ? "|" : " ";
        String brazoIzquierdo = etapa >= 3 ? "/" : " ";
        String brazoDerecho = etapa >= 4 ? "\\" : " ";
        String piernaIzquierda = etapa >= 5 ? "/" : " ";
        String piernaDerecha = etapa >= 6 ? "\\" : " ";
        return "  +---+\n"
                + "  |   |\n"
                + "  " + cabeza + "   |\n"
                + " " + brazoIzquierdo + torso + brazoDerecho + "  |\n"
                + " " + piernaIzquierda + " " + piernaDerecha + "  |\n"
                + "      |\n"
                + "=========\n";
    }
}

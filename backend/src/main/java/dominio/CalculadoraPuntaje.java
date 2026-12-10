package dominio;

import app.dtos.Dificultad;

/**
 * Regla pura de dominio para el calculo determinista del puntaje al ganar una partida (US-04, US-09).
 *
 * <p>Formula especificada en ERS §3.3:
 * {@code Math.round((intentosRestantes * 100 + longitudPalabra * 20) * M_dificultad)}.</p>
 */
public final class CalculadoraPuntaje {

    private static final int PUNTOS_POR_INTENTO = 100;
    private static final int PUNTOS_POR_LETRA = 20;

    private CalculadoraPuntaje() {
        // Clase utilitaria de dominio sin estado
    }

    /**
     * Calcula el puntaje final de una partida ganada a partir de los intentos restantes,
     * la longitud de letras de la palabra y el multiplicador de la dificultad.
     *
     * @param intentosRestantes intentos restantes al finalizar ({@code >= 0})
     * @param longitudPalabra cantidad de letras de la palabra secreta ({@code > 0})
     * @param dificultad dificultad activa de la partida (no nula)
     * @return puntaje entero redondeado
     * @throws IllegalArgumentException si {@code dificultad} es nula, {@code intentosRestantes < 0}
     *         o {@code longitudPalabra <= 0}
     */
    public static int calcular(int intentosRestantes, int longitudPalabra, Dificultad dificultad) {
        if (dificultad == null) {
            throw new IllegalArgumentException("dificultad no puede ser nula");
        }
        if (intentosRestantes < 0) {
            throw new IllegalArgumentException("intentosRestantes no puede ser negativo");
        }
        if (longitudPalabra <= 0) {
            throw new IllegalArgumentException("longitudPalabra debe ser mayor que cero");
        }
        long base = (long) intentosRestantes * PUNTOS_POR_INTENTO + (long) longitudPalabra * PUNTOS_POR_LETRA;
        return Math.toIntExact(Math.round(base * dificultad.getMultiplicador()));
    }
}

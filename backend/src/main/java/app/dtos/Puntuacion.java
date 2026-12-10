package app.dtos;

/**
 * Registro inmutable de una partida ganada para la tabla Top 10 y persistencia CSV (US-09).
 *
 * @param nombre nombre del jugador
 * @param palabra palabra secreta adivinada
 * @param dificultad dificultad jugada
 * @param intentosRestantes intentos restantes al ganar (criterio de desempate en Top 10)
 * @param puntos puntaje calculado exclusivamente por el backend
 */
public record Puntuacion(
        String nombre,
        String palabra,
        Dificultad dificultad,
        int intentosRestantes,
        int puntos) {

    /**
     * Valida los datos obligatorios e invariantes numericas.
     */
    public Puntuacion {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("nombre no puede ser nulo ni estar vacio");
        }
        if (palabra == null || palabra.isBlank()) {
            throw new IllegalArgumentException("palabra no puede ser nula ni estar vacia");
        }
        if (dificultad == null) {
            throw new IllegalArgumentException("dificultad no puede ser nula");
        }
        if (intentosRestantes < 0) {
            throw new IllegalArgumentException("intentosRestantes no puede ser negativo");
        }
        if (puntos < 0) {
            throw new IllegalArgumentException("puntos no puede ser negativo");
        }
    }
}

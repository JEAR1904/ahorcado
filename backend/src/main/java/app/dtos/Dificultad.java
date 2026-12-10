package app.dtos;

/**
 * Niveles de dificultad, intentos permitidos (US-06) y multiplicador de puntaje (US-09).
 */
public enum Dificultad {
    /** Facil: 10 intentos, multiplicador 1.0. */
    FACIL("Fácil", 10, 1.0),
    /** Media: 7 intentos (valor por defecto), multiplicador 1.5. */
    MEDIA("Media", 7, 1.5),
    /** Dificil: 5 intentos, multiplicador 2.0. */
    DIFICIL("Difícil", 5, 2.0);

    private final String nombre;
    private final int intentos;
    private final double multiplicador;

    Dificultad(String nombre, int intentos, double multiplicador) {
        this.nombre = nombre;
        this.intentos = intentos;
        this.multiplicador = multiplicador;
    }

    /**
     * Nombre legible para mostrar en consola.
     *
     * @return por ejemplo "Fácil"
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Intentos maximos permitidos en este nivel.
     *
     * @return 10, 7 o 5
     */
    public int getIntentos() {
        return intentos;
    }

    /**
     * Multiplicador aplicado al calculo de puntaje al ganar la partida (US-09).
     *
     * @return 1.0 (FACIL), 1.5 (MEDIA) o 2.0 (DIFICIL)
     */
    public double getMultiplicador() {
        return multiplicador;
    }
}

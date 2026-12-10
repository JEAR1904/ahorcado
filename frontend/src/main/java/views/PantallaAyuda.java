package views;

import services.Consola;
import app.dtos.Dificultad;

/**
 * Pantalla de Ayuda: reglas, comandos y ejemplo de partida (US-10).
 */
public final class PantallaAyuda {

    private PantallaAyuda() {
    }

    /** Mensaje para volver al menu (CP-25). */
    public static final String VOLVER = "Presiona Enter para volver al menú principal...";

    /**
     * Muestra la ayuda y espera a que el jugador confirme para volver al menu (CP-24, CP-25).
     *
     * @param consola entrada y salida
     */
    public static void mostrar(Consola consola) {
        consola.imprimir(texto());
        consola.preguntar(VOLVER);
        consola.linea();
    }

    /**
     * Texto completo de la ayuda.
     *
     * @return reglas, comandos y ejemplo listos para imprimir
     */
    public static String texto() {
        StringBuilder texto = new StringBuilder();
        texto.append("=== AYUDA ===\n\n");
        texto.append("REGLAS\n");
        texto.append("1. El juego elige al azar una palabra secreta según la dificultad.\n");
        texto.append("2. La palabra se muestra con un guion por cada letra.\n");
        texto.append("3. Escribe UNA letra (A-Z) y presiona Enter.\n");
        texto.append("4. Si la letra está en la palabra, se revela en todas sus posiciones.\n");
        texto.append("5. Si no está, pierdes un intento y el dibujo del ahorcado avanza.\n");
        texto.append("6. Una letra repetida o inválida no te quita intentos.\n");
        texto.append("7. Ganas al descubrir toda la palabra; pierdes si te quedas sin intentos.\n");
        texto.append("Intentos por dificultad:");
        for (Dificultad dificultad : Dificultad.values()) {
            texto.append(' ').append(dificultad.getNombre()).append(' ').append(dificultad.getIntentos()).append(',');
        }
        texto.setLength(texto.length() - 1);
        texto.append(".\n\n");
        texto.append("COMANDOS\n");
        texto.append("- En el menú principal escribe el número de la opción (1-6).\n");
        texto.append("- En una partida escribe una letra; las vocales con acento cuentan igual\n");
        texto.append("  si la normalización de acentos está activada (Configuración).\n");
        texto.append("- En Configuración puedes fijar una semilla para repetir la misma palabra.\n\n");
        texto.append("EJEMPLO DE PARTIDA (palabra CASA, dificultad Media)\n");
        texto.append("Palabra: _ _ _ _    Intentos: 7 / 7\n");
        texto.append("Letra: A  ->  _ A _ A    ¡Bien! La letra está en la palabra.\n");
        texto.append("Letra: E  ->  _ A _ A    No está. Intentos: 6 / 7\n");
        texto.append("Letra: C  ->  C A _ A    ¡Bien! La letra está en la palabra.\n");
        texto.append("Letra: S  ->  C A S A    ¡GANASTE!\n");
        return texto.toString();
    }
}

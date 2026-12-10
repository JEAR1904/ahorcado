package views;

import services.Consola;
import app.dtos.Puntuacion;
import app.dtos.ServicioJuego;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

/**
 * Tabla Top 10 y guardado de la puntuacion al terminar (US-09, tarea #37).
 */
public final class PantallaPuntuaciones {

    /** Encabezado de la tabla. */
    public static final String TITULO = "=== TOP 10 ===";
    /** Mensaje cuando aun no hay registros. */
    public static final String SIN_REGISTROS = "Aún no hay puntuaciones. ¡Juega una partida!";

    private static final int ANCHO_NOMBRE = 15;

    private final Consola consola;
    private final ServicioJuego servicio;

    /**
     * Crea la pantalla.
     *
     * @param consola entrada y salida
     * @param servicio logica del juego
     */
    public PantallaPuntuaciones(Consola consola, ServicioJuego servicio) {
        this.consola = Objects.requireNonNull(consola, "consola");
        this.servicio = Objects.requireNonNull(servicio, "servicio");
    }

    /**
     * Arma la tabla en el orden que la entrega el backend (ya ordenada).
     *
     * @param puntuaciones lista del backend (0 a 10 elementos)
     * @return tabla lista para imprimir
     */
    public static String formatear(List<Puntuacion> puntuaciones) {
        StringBuilder texto = new StringBuilder(TITULO).append('\n');
        if (puntuaciones.isEmpty()) {
            return texto.append(SIN_REGISTROS).append('\n').toString();
        }
        texto.append(String.format("%-3s %-15s %-15s %-8s %8s %6s%n",
                "#", "Jugador", "Palabra", "Nivel", "Intentos", "Puntos"));
        int posicion = 1;
        for (Puntuacion p : puntuaciones) {
            texto.append(String.format("%-3d %-15s %-15s %-8s %8d %6d%n",
                    posicion, recortar(p.nombre()), recortar(p.palabra()), p.dificultad().getNombre(),
                    p.intentosRestantes(), p.puntos()));
            posicion++;
        }
        return texto.toString();
    }

    private static String recortar(String texto) {
        return texto.length() <= ANCHO_NOMBRE ? texto : texto.substring(0, ANCHO_NOMBRE);
    }

    /** Muestra la tabla Top 10. */
    public void mostrar() {
        try {
            consola.imprimir(formatear(servicio.obtenerTop10()));
        } catch (IOException e) {
            consola.linea("No se pudieron leer las puntuaciones: " + e.getMessage());
        }
    }

    /** Al terminar una partida, pregunta si se guarda el resultado y muestra el Top 10. */
    public void ofrecerGuardar() {
        String respuesta = consola.preguntar("¿Guardar tu puntuación? (S/N): ");
        if (respuesta == null || !respuesta.trim().equalsIgnoreCase("S")) {
            return;
        }
        String nombre = consola.preguntar("Tu nombre: ");
        if (nombre == null || nombre.isBlank()) {
            nombre = "Anónimo";
        }
        try {
            servicio.guardarPuntuacion(nombre.trim());
            consola.linea("Puntuación guardada.");
            mostrar();
        } catch (IOException e) {
            consola.linea("No se pudo guardar la puntuación: " + e.getMessage());
        }
    }
}

package views;

import services.Consola;
import app.dtos.Dificultad;
import app.dtos.ServicioJuego;
import java.util.Objects;
import java.util.Optional;

/**
 * Menu de dificultad con validacion (US-06, tarea #25).
 */
public final class PantallaDificultad {

    private final Consola consola;
    private final ServicioJuego servicio;

    /**
     * Crea la pantalla.
     *
     * @param consola entrada y salida
     * @param servicio logica del juego
     */
    public PantallaDificultad(Consola consola, ServicioJuego servicio) {
        this.consola = Objects.requireNonNull(consola, "consola");
        this.servicio = Objects.requireNonNull(servicio, "servicio");
    }

    /**
     * Convierte la opcion escrita ("1", "2" o "3") en una dificultad.
     *
     * @param entrada texto capturado
     * @return la dificultad, o vacio si la opcion no es valida
     */
    public static Optional<Dificultad> desdeOpcion(String entrada) {
        if (entrada == null) {
            return Optional.empty();
        }
        Dificultad[] niveles = Dificultad.values();
        String limpia = entrada.trim();
        for (int i = 0; i < niveles.length; i++) {
            if (String.valueOf(i + 1).equals(limpia)) {
                return Optional.of(niveles[i]);
            }
        }
        return Optional.empty();
    }

    /** Muestra las opciones, lee la eleccion y la aplica si es valida. */
    public void mostrar() {
        Dificultad actual = servicio.getDificultad();
        consola.linea("Dificultad actual: " + describir(actual));
        Dificultad[] niveles = Dificultad.values();
        for (int i = 0; i < niveles.length; i++) {
            consola.linea((i + 1) + ") " + describir(niveles[i]));
        }
        Optional<Dificultad> elegida = desdeOpcion(consola.preguntar("Elige una opción (1-" + niveles.length + "): "));
        if (elegida.isPresent()) {
            servicio.setDificultad(elegida.get());
            consola.linea("Dificultad cambiada a " + describir(elegida.get()) + ".");
        } else {
            consola.linea("Opción no válida. Se mantiene " + describir(actual) + ".");
        }
    }

    private static String describir(Dificultad dificultad) {
        return dificultad.getNombre() + " (" + dificultad.getIntentos() + " intentos)";
    }
}

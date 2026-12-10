package views;

import services.Consola;
import app.dtos.ServicioJuego;
import java.util.Objects;

/**
 * Pantalla de Configuracion: normalizar acentos (US-08, tarea #34)
 * y semilla reproducible (US-11, tarea #43).
 */
public final class PantallaConfiguracion {

    private final Consola consola;
    private final ServicioJuego servicio;

    /**
     * Crea la pantalla.
     *
     * @param consola entrada y salida
     * @param servicio logica del juego
     */
    public PantallaConfiguracion(Consola consola, ServicioJuego servicio) {
        this.consola = Objects.requireNonNull(consola, "consola");
        this.servicio = Objects.requireNonNull(servicio, "servicio");
    }

    /** Muestra las opciones hasta que el jugador elige Volver. */
    public void mostrar() {
        while (true) {
            consola.linea("1) Normalizar acentos (Á = A): " + estadoAcentos());
            consola.linea("2) Semilla: " + servicio.getSemilla().map(String::valueOf).orElse("aleatoria"));
            consola.linea("3) Volver");
            String opcion = consola.preguntar("Elige una opción: ");
            if (opcion == null) {
                return;
            }
            switch (opcion.trim()) {
                case "1":
                    alternarAcentos();
                    break;
                case "2":
                    pedirSemilla();
                    break;
                case "3":
                    return;
                default:
                    consola.linea("Opción no válida. Escribe 1, 2 o 3.");
                    break;
            }
        }
    }

    private String estadoAcentos() {
        return servicio.isNormalizarAcentos() ? "ACTIVADO" : "DESACTIVADO";
    }

    private void alternarAcentos() {
        servicio.setNormalizarAcentos(!servicio.isNormalizarAcentos());
        consola.linea("Normalizar acentos: " + estadoAcentos() + ".");
    }

    private void pedirSemilla() {
        String texto = consola.preguntar("Escribe un número entero (Enter para aleatoria): ");
        if (texto == null) {
            return;
        }
        if (texto.isBlank()) {
            servicio.setSemilla(null);
            consola.linea("Semilla quitada: la palabra se elegirá al azar.");
            return;
        }
        try {
            long semilla = Long.parseLong(texto.trim());
            servicio.setSemilla(semilla);
            consola.linea("Semilla fijada en " + semilla + ".");
        } catch (NumberFormatException e) {
            consola.linea("Semilla no válida: escribe un número entero.");
        }
    }
}

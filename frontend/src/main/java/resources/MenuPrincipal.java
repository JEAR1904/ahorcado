package resources;

import app.dtos.ServicioJuego;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.Objects;
import java.util.Optional;
import services.Consola;
import views.PantallaAyuda;
import views.PantallaConfiguracion;
import views.PantallaDificultad;
import views.PantallaPartida;
import views.PantallaPuntuaciones;

/**
 * Menu principal de la consola (US-01).
 *
 * <p>Muestra las 6 opciones, valida lo que escribe el jugador, abre la pantalla
 * elegida y repite el menu hasta que elige Salir.</p>
 */
public final class MenuPrincipal {

    /** Encabezado del menu. */
    public static final String TITULO = "=== JUEGO DEL AHORCADO ===";
    /** Mensaje para una opcion que no existe (CP-02). */
    public static final String OPCION_NO_VALIDA = "Opción no válida. Escribe un número del 1 al 6.";
    /** Mensaje al salir (CP-03). */
    public static final String DESPEDIDA = "¡Gracias por jugar! Hasta luego.";

    private final Consola consola;
    private final ServicioJuego servicio;

    /**
     * Crea el menu sin backend conectado.
     *
     * @param entrada de donde se leen las opciones
     * @param salida donde se escribe el menu
     */
    public MenuPrincipal(InputStream entrada, PrintStream salida) {
        this(entrada, salida, new ServicioNoDisponible());
    }

    /**
     * Crea el menu conectado al backend.
     *
     * @param entrada de donde se leen las opciones (System.in en el juego real)
     * @param salida donde se escribe el menu (System.out en el juego real)
     * @param servicio logica del juego (implementacion del backend)
     */
    public MenuPrincipal(InputStream entrada, PrintStream salida, ServicioJuego servicio) {
        this.consola = new Consola(entrada, salida);
        this.servicio = Objects.requireNonNull(servicio, "servicio");
    }

    /**
     * Texto del menu con sus opciones numeradas (CP-01).
     *
     * @return menu listo para imprimir
     */
    public static String textoMenu() {
        StringBuilder texto = new StringBuilder();
        texto.append(TITULO).append('\n');
        for (OpcionMenu opcion : OpcionMenu.values()) {
            texto.append(opcion.getNumero()).append(") ").append(opcion.getTexto()).append('\n');
        }
        return texto.toString();
    }

    /**
     * Muestra el menu y atiende opciones hasta que el jugador elige Salir
     * o se termina la entrada.
     */
    public void ejecutar() {
        while (true) {
            consola.imprimir(textoMenu());
            String linea = consola.preguntar("Elige una opción: ");
            if (linea == null) {
                consola.linea();
                consola.linea(DESPEDIDA);
                return;
            }
            Optional<OpcionMenu> opcion = OpcionMenu.desde(linea);
            if (opcion.isEmpty()) {
                consola.linea(OPCION_NO_VALIDA);
            } else if (opcion.get() == OpcionMenu.SALIR) {
                consola.linea(DESPEDIDA);
                return;
            } else {
                atender(opcion.get());
            }
        }
    }

    /**
     * Abre la pantalla de la opcion elegida. Si el backend avisa un problema
     * (por ejemplo, que no esta conectado), se muestra y se regresa al menu.
     *
     * @param opcion opcion elegida (distinta de Salir)
     */
    private void atender(OpcionMenu opcion) {
        consola.linea();
        consola.linea("[" + opcion.getTexto() + "]");
        try {
            switch (opcion) {
                case NUEVA_PARTIDA:
                    new PantallaPartida(consola, servicio).jugar();
                    break;
                case DIFICULTAD:
                    new PantallaDificultad(consola, servicio).mostrar();
                    break;
                case PUNTUACIONES:
                    new PantallaPuntuaciones(consola, servicio).mostrar();
                    break;
                case AYUDA:
                    PantallaAyuda.mostrar(consola);
                    break;
                case CONFIGURACION:
                    new PantallaConfiguracion(consola, servicio).mostrar();
                    break;
                default:
                    break;
            }
        } catch (IllegalStateException e) {
            consola.linea(e.getMessage());
        }
        consola.linea();
    }
}

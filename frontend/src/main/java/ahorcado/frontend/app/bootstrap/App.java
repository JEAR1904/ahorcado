package ahorcado.frontend.app.bootstrap;

import app.dtos.ServicioJuego;
import java.util.ServiceLoader;
import resources.MenuPrincipal;
import resources.ServicioNoDisponible;

/**
 * Punto de entrada del Juego del Ahorcado (modulo frontend).
 */
public final class App {

    /** Version mostrada al iniciar. */
    public static final String VERSION = "1.0.0";

    private App() {
    }

    /**
     * Busca la implementacion del backend registrada en
     * {@code META-INF/services/app.dtos.ServicioJuego}. Si todavia no existe,
     * usa {@link ServicioNoDisponible}.
     *
     * @return servicio del juego
     */
    public static ServicioJuego cargarServicio() {
        return ServiceLoader.load(ServicioJuego.class).findFirst().orElseGet(ServicioNoDisponible::new);
    }

    /**
     * Inicia la aplicacion de consola mostrando el menu principal (US-01).
     *
     * @param args argumentos de linea de comandos (no se usan)
     */
    public static void main(String[] args) {
        System.out.println("Juego del Ahorcado v" + VERSION + " - Equipo 2 - Metodos Agiles - ITC");
        new MenuPrincipal(System.in, System.out, cargarServicio()).ejecutar();
    }
}

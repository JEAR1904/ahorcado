package app.casosuso;

import dominio.CalculadoraPuntaje;
import dominio.EstadoPartida;
import app.dtos.EstadoJuego;
import app.dtos.Puntuacion;
import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import servicios.puertos.Repositorio;

/**
 * Orquestador del caso de uso US-09: calculo de puntaje en backend al ganar una partida,
 * sanitizacion del nombre del jugador, persistencia mediante {@link Repositorio}
 * y consulta del ranking Top 10 ordenado descendentemente.
 */
public final class GestionarPuntuacionesUC {

    /** Cantidad maxima de registros devueltos en la tabla de ranking. */
    public static final int LIMITE_TOP = 10;

    private static final Comparator<Puntuacion> ORDEN_TOP = Comparator
            .comparingInt(Puntuacion::puntos)
            .reversed()
            .thenComparing(Comparator.comparingInt(Puntuacion::intentosRestantes).reversed());

    private final Repositorio<Puntuacion, ?> repositorioPuntuaciones;

    /**
     * Crea el orquestador con el puerto de persistencia de puntuaciones inyectado (DIP).
     *
     * @param repositorioPuntuaciones puerto CRUD para almacenar y consultar puntuaciones (no nulo)
     * @throws IllegalArgumentException si {@code repositorioPuntuaciones} es nulo
     */
    public GestionarPuntuacionesUC(Repositorio<Puntuacion, ?> repositorioPuntuaciones) {
        if (repositorioPuntuaciones == null) {
            throw new IllegalArgumentException("repositorioPuntuaciones no puede ser nulo");
        }
        this.repositorioPuntuaciones = repositorioPuntuaciones;
    }

    /**
     * Valida que la partida este ganada, calcula el puntaje con {@link CalculadoraPuntaje},
     * sanitiza el nombre y persiste el registro de {@link Puntuacion}.
     *
     * @param partidaActual estado actual de la partida (debe estar en {@link EstadoJuego#GANADA})
     * @param nombre nombre del jugador (no nulo ni en blanco)
     * @return registro {@link Puntuacion} persistido con el puntaje calculado
     * @throws IllegalStateException si no hay partida iniciada o no esta en estado {@link EstadoJuego#GANADA}
     * @throws IllegalArgumentException si {@code nombre} es nulo o queda vacio tras sanitizar
     * @throws IOException si ocurre un error al escribir en la persistencia
     */
    public Puntuacion guardar(EstadoPartida partidaActual, String nombre) throws IOException {
        if (partidaActual == null) {
            throw new IllegalStateException("No existe una partida iniciada");
        }
        if (partidaActual.estado() != EstadoJuego.GANADA) {
            throw new IllegalStateException("Solo se puede guardar puntuacion de una partida ganada");
        }
        String nombreLimpio = sanitizarNombre(nombre);
        int puntos = CalculadoraPuntaje.calcular(
                partidaActual.intentosRestantes(),
                partidaActual.palabraOculta().longitudLetras(),
                partidaActual.dificultad());
        Puntuacion registro = new Puntuacion(
                nombreLimpio,
                partidaActual.palabraOculta().textoOriginal(),
                partidaActual.dificultad(),
                partidaActual.intentosRestantes(),
                puntos);
        return repositorioPuntuaciones.guardar(registro);
    }

    /**
     * Consulta hasta las 10 mejores puntuaciones ordenadas descendentemente por {@code puntos}
     * y desempatadas descendentemente por {@code intentosRestantes}.
     *
     * @return lista inmutable con entre 0 y 10 puntuaciones
     * @throws IOException si ocurre un error al leer la persistencia
     */
    public List<Puntuacion> obtenerTop10() throws IOException {
        return repositorioPuntuaciones.listarTodos().stream()
                .sorted(ORDEN_TOP)
                .limit(LIMITE_TOP)
                .toList();
    }

    private static String sanitizarNombre(String nombre) {
        if (nombre == null) {
            throw new IllegalArgumentException("nombre no puede ser nulo ni estar vacio");
        }
        String limpio = nombre
                .replace("\r\n", " ")
                .replace('\r', ' ')
                .replace('\n', ' ')
                .replace(',', ' ')
                .trim();
        if (limpio.isBlank()) {
            throw new IllegalArgumentException("nombre no puede ser nulo ni estar vacio");
        }
        return limpio;
    }
}

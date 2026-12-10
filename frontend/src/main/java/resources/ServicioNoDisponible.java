package resources;

import app.dtos.Dificultad;
import app.dtos.Puntuacion;
import app.dtos.ResultadoIntento;
import app.dtos.ServicioJuego;
import app.dtos.VistaPartida;
import java.util.List;
import java.util.Optional;

/**
 * Se usa mientras el backend no registre su implementacion de {@link ServicioJuego}.
 *
 * <p>Cada metodo avisa que el juego aun no esta disponible; el menu atrapa el
 * aviso y lo muestra al jugador sin cerrar el programa.</p>
 */
public final class ServicioNoDisponible implements ServicioJuego {

    /** Mensaje que ve el jugador. */
    public static final String MENSAJE = "El juego aún no está disponible: falta conectar el backend.";

    private static IllegalStateException noDisponible() {
        return new IllegalStateException(MENSAJE);
    }

    @Override
    public VistaPartida nuevaPartida() {
        throw noDisponible();
    }

    @Override
    public ResultadoIntento intentarLetra(String entrada) {
        throw noDisponible();
    }

    @Override
    public VistaPartida vistaActual() {
        throw noDisponible();
    }

    @Override
    public Dificultad getDificultad() {
        throw noDisponible();
    }

    @Override
    public void setDificultad(Dificultad dificultad) {
        throw noDisponible();
    }

    @Override
    public boolean isNormalizarAcentos() {
        throw noDisponible();
    }

    @Override
    public void setNormalizarAcentos(boolean activar) {
        throw noDisponible();
    }

    @Override
    public Optional<Long> getSemilla() {
        throw noDisponible();
    }

    @Override
    public void setSemilla(Long semilla) {
        throw noDisponible();
    }

    @Override
    public Puntuacion guardarPuntuacion(String nombre) {
        throw noDisponible();
    }

    @Override
    public List<Puntuacion> obtenerTop10() {
        throw noDisponible();
    }
}

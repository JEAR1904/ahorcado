package app.dtos;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Contrato SPI entre la capa de presentacion (frontend) y la capa de negocio (backend).
 *
 * <p>El frontend interactua exclusivamente con esta interfaz descubierta mediante
 * {@link java.util.ServiceLoader}. El backend nunca retorna mensajes destinados a consola;
 * todas las respuestas se expresan mediante enums y DTOs inmutables.</p>
 */
public interface ServicioJuego {

    // ----------------------------------------------------------- Partida

    /**
     * Inicia una partida nueva con la dificultad y configuracion vigentes (US-02, US-07, US-11).
     *
     * @return instantanea inicial con guiones, cero aciertos, intentos completos y palabra oculta
     * @throws IllegalStateException si el diccionario no tiene palabras para la dificultad activa
     */
    VistaPartida nuevaPartida();

    /**
     * Evalua la entrada del jugador para la partida en curso (US-03, US-04, US-08).
     *
     * @param entrada texto tal cual lo capturo la consola (puede ser invalido o nulo)
     * @return resultado del intento; consultar {@link #vistaActual()} para el estado actualizado
     * @throws IllegalStateException si no existe una partida iniciada
     */
    ResultadoIntento intentarLetra(String entrada);

    /**
     * Devuelve el estado actual de la partida para redibujar la interfaz (US-02 a US-05).
     *
     * @return instantanea inmutable de la partida
     * @throws IllegalStateException si no existe una partida iniciada
     */
    VistaPartida vistaActual();

    // ----------------------------------------------------- Configuracion

    /**
     * Dificultad configurada para las siguientes partidas (US-06).
     *
     * @return dificultad vigente (por defecto {@link Dificultad#MEDIA})
     */
    Dificultad getDificultad();

    /**
     * Cambia la dificultad que se usara al iniciar la siguiente partida (US-06).
     *
     * @param dificultad nueva dificultad (no nula)
     * @throws IllegalArgumentException si {@code dificultad} es {@code null}, conservando la vigente
     */
    void setDificultad(Dificultad dificultad);

    /**
     * Indica si la normalizacion de acentos esta activa (US-08).
     *
     * @return {@code true} si vocales acentuadas equivalen a su vocal base (por defecto activa)
     */
    boolean isNormalizarAcentos();

    /**
     * Activa o desactiva la normalizacion de acentos (US-08).
     *
     * @param activar {@code true} para activarla; {@code false} para comparacion exacta
     */
    void setNormalizarAcentos(boolean activar);

    /**
     * Semilla configurada para seleccion reproducible de palabras (US-11).
     *
     * @return la semilla configurada, o vacio si opera en modo aleatorio estandar
     */
    Optional<Long> getSemilla();

    /**
     * Configura o limpia la semilla del generador aleatorio (US-11).
     *
     * @param semilla valor numerico determinista, o {@code null} para modo aleatorio estandar
     */
    void setSemilla(Long semilla);

    // ------------------------------------------------------ Puntuaciones

    /**
     * Calcula el puntaje de la partida ganada y persiste el registro en {@code puntuaciones.csv} (US-09).
     *
     * @param nombre nombre del jugador (no nulo ni vacio)
     * @return registro {@link Puntuacion} persistido con el puntaje calculado por el backend
     * @throws IllegalStateException si no hay partida activa o su estado no es {@link EstadoJuego#GANADA}
     * @throws IllegalArgumentException si {@code nombre} es nulo o esta en blanco
     * @throws IOException si ocurre un error al escribir en el archivo de puntuaciones
     */
    Puntuacion guardarPuntuacion(String nombre) throws IOException;

    /**
     * Consulta hasta las 10 mejores puntuaciones ordenadas descendentemente (US-09).
     *
     * <p>Si el archivo de puntuaciones aun no existe, retorna una lista vacia sin error.</p>
     *
     * @return lista inmutable de 0 a 10 puntuaciones ordenadas por puntaje y desempate por intentos restantes
     * @throws IOException si ocurre un error al leer el archivo de puntuaciones
     */
    List<Puntuacion> obtenerTop10() throws IOException;
}

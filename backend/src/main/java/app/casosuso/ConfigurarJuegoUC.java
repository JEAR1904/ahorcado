package app.casosuso;

import dominio.ConfiguracionJuego;
import java.util.Optional;
import servicios.puertos.GeneradorAleatorio;

/**
 * Orquestador de los casos de uso US-08 y US-11:
 * consulta y actualizacion de la normalizacion configurable de acentos y de la semilla reproducible.
 */
public final class ConfigurarJuegoUC {

    /**
     * Activa o desactiva la normalizacion de acentos devolviendo una nueva configuracion inmutable.
     *
     * @param actual configuracion vigente (no nula)
     * @param activar {@code true} para activar normalizacion; {@code false} para comparacion exacta
     * @return nueva configuracion con la opcion actualizada
     * @throws IllegalArgumentException si {@code actual} es nula
     */
    public ConfiguracionJuego configurarNormalizacionAcentos(ConfiguracionJuego actual, boolean activar) {
        validarConfiguracion(actual);
        return actual.conNormalizarAcentos(activar);
    }

    /**
     * Consulta si la normalizacion de acentos se encuentra activa en la configuracion vigente.
     *
     * @param actual configuracion vigente (no nula)
     * @return {@code true} si la normalizacion esta activada
     * @throws IllegalArgumentException si {@code actual} es nula
     */
    public boolean estaNormalizacionAcentosActiva(ConfiguracionJuego actual) {
        validarConfiguracion(actual);
        return actual.normalizarAcentos();
    }

    /**
     * Actualiza la semilla en la configuracion devolviendo una nueva instancia inmutable (US-11).
     *
     * @param actual configuracion vigente (no nula)
     * @param semilla valor numerico determinista, o {@code null} para modo aleatorio estandar
     * @return nueva configuracion con la semilla actualizada
     * @throws IllegalArgumentException si {@code actual} es nula
     */
    public ConfiguracionJuego configurarSemilla(ConfiguracionJuego actual, Long semilla) {
        validarConfiguracion(actual);
        return actual.conSemilla(semilla);
    }

    /**
     * Actualiza la semilla en la configuracion y reinicia el generador aleatorio asociado (US-11).
     *
     * @param actual configuracion vigente (no nula)
     * @param semilla valor numerico determinista, o {@code null} para modo aleatorio estandar
     * @param generador puerto de generacion aleatoria a reconfigurar (no nulo)
     * @return nueva configuracion con la semilla actualizada
     * @throws IllegalArgumentException si {@code actual} o {@code generador} son nulos
     */
    public ConfiguracionJuego configurarSemilla(
            ConfiguracionJuego actual,
            Long semilla,
            GeneradorAleatorio generador) {
        validarConfiguracion(actual);
        if (generador == null) {
            throw new IllegalArgumentException("El generador aleatorio no puede ser nulo");
        }
        generador.configurarSemilla(semilla);
        return actual.conSemilla(semilla);
    }

    /**
     * Consulta la semilla vigente en la configuracion de juego (US-11).
     *
     * @param actual configuracion vigente (no nula)
     * @return semilla configurada o {@link Optional#empty()} en modo aleatorio estandar
     * @throws IllegalArgumentException si {@code actual} es nula
     */
    public Optional<Long> obtenerSemilla(ConfiguracionJuego actual) {
        validarConfiguracion(actual);
        return actual.semilla();
    }

    private static void validarConfiguracion(ConfiguracionJuego actual) {
        if (actual == null) {
            throw new IllegalArgumentException("La configuracion actual no puede ser nula");
        }
    }
}

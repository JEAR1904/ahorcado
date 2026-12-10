package app.casosuso;

import dominio.ConfiguracionJuego;
import app.dtos.Dificultad;

/**
 * Orquestador del caso de uso US-06: consulta y actualizacion del nivel de dificultad.
 */
public final class ConfigurarDificultadUC {

    /**
     * Actualiza el nivel de dificultad generando una nueva configuracion inmutable.
     *
     * @param actual configuracion vigente (no nula)
     * @param nuevaDificultad nivel de dificultad seleccionado (no nulo)
     * @return nueva configuracion con la dificultad aplicada
     * @throws IllegalArgumentException si {@code actual} o {@code nuevaDificultad} son nulos
     */
    public ConfiguracionJuego ejecutar(ConfiguracionJuego actual, Dificultad nuevaDificultad) {
        validarConfiguracion(actual);
        return actual.conDificultad(nuevaDificultad);
    }

    /**
     * Obtiene la dificultad vigente de la configuracion actual.
     *
     * @param actual configuracion vigente (no nula)
     * @return nivel de dificultad activo
     * @throws IllegalArgumentException si {@code actual} es nula
     */
    public Dificultad obtenerActual(ConfiguracionJuego actual) {
        validarConfiguracion(actual);
        return actual.dificultad();
    }

    /**
     * Obtiene los intentos maximos correspondientes a la dificultad vigente.
     *
     * @param actual configuracion vigente (no nula)
     * @return intentos maximos permitidos (10, 7 o 5)
     * @throws IllegalArgumentException si {@code actual} es nula
     */
    public int obtenerIntentosMaximos(ConfiguracionJuego actual) {
        validarConfiguracion(actual);
        return actual.intentosMaximos();
    }

    private static void validarConfiguracion(ConfiguracionJuego actual) {
        if (actual == null) {
            throw new IllegalArgumentException("La configuracion actual no puede ser nula");
        }
    }
}

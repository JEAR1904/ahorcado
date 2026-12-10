package app.casosuso;

import dominio.ConfiguracionJuego;
import dominio.EstadoPartida;
import app.dtos.EstadoJuego;
import app.dtos.ResultadoIntento;
import java.util.Locale;

/**
 * Orquestador de los casos de uso US-03, US-04 y US-08: validacion de letras, control de repetidas,
 * revelado de posiciones coincidentes (con normalizacion configurable de acentos), descuento de intentos
 * y transicion automatica de fin de partida ({@code GANADA} / {@code PERDIDA}).
 */
public final class ProcesarIntentoLetraUC {

    /**
     * Resultado inmutable de evaluar un intento de letra sobre una partida.
     *
     * @param nuevoEstado estado resultante de la partida (incluyendo transicion a {@code GANADA} o {@code PERDIDA})
     * @param resultado clasificacion del intento para el consumidor SPI
     */
    public record ResultadoProcesamiento(EstadoPartida nuevoEstado, ResultadoIntento resultado) {

        /**
         * Valida que los campos del resultado no sean nulos.
         */
        public ResultadoProcesamiento {
            if (nuevoEstado == null) {
                throw new IllegalArgumentException("nuevoEstado no puede ser nulo");
            }
            if (resultado == null) {
                throw new IllegalArgumentException("resultado no puede ser nulo");
            }
        }
    }

    /**
     * Evalua la entrada del jugador empleando la configuracion por defecto de normalizacion de acentos.
     *
     * @param estadoActual estado actual de la partida en memoria
     * @param entrada texto introducido por el jugador (puede ser nulo o invalido)
     * @return nuevo estado inmutable (con cierre evaluado) y resultado del intento
     * @throws IllegalStateException si {@code estadoActual} es nulo (no hay partida iniciada)
     */
    public ResultadoProcesamiento ejecutar(EstadoPartida estadoActual, String entrada) {
        return ejecutar(estadoActual, entrada, ConfiguracionJuego.NORMALIZAR_ACENTOS_POR_DEFECTO);
    }

    /**
     * Evalua la entrada del jugador, genera el nuevo estado de partida aplicando la normalizacion de acentos
     * configurada y transiciona automaticamente a {@link EstadoJuego#GANADA} o {@link EstadoJuego#PERDIDA}
     * cuando corresponda (US-03, US-04, US-08).
     *
     * @param estadoActual estado actual de la partida en memoria
     * @param entrada texto introducido por el jugador (puede ser nulo o invalido)
     * @param normalizarAcentos {@code true} para equiparar vocales acentuadas con su vocal base (preservando Ñ)
     * @return nuevo estado inmutable (con cierre evaluado) y resultado del intento
     * @throws IllegalStateException si {@code estadoActual} es nulo (no hay partida iniciada)
     */
    public ResultadoProcesamiento ejecutar(
            EstadoPartida estadoActual,
            String entrada,
            boolean normalizarAcentos) {
        if (estadoActual == null) {
            throw new IllegalStateException("No existe una partida iniciada");
        }
        if (estadoActual.estado() != EstadoJuego.EN_CURSO) {
            return new ResultadoProcesamiento(estadoActual, ResultadoIntento.PARTIDA_TERMINADA);
        }
        if (entrada == null || entrada.length() != 1) {
            return new ResultadoProcesamiento(estadoActual, ResultadoIntento.INVALIDA);
        }
        char letra = entrada.toUpperCase(Locale.ROOT).charAt(0);
        if (!esLetraAlfabeticaValida(letra)) {
            return new ResultadoProcesamiento(estadoActual, ResultadoIntento.INVALIDA);
        }
        if (estadoActual.yaFueUsada(letra, normalizarAcentos)) {
            return new ResultadoProcesamiento(estadoActual, ResultadoIntento.REPETIDA);
        }
        if (estadoActual.palabraOculta().contieneLetra(letra, normalizarAcentos)) {
            EstadoPartida actualizado = estadoActual.registrarAcierto(letra, normalizarAcentos).evaluarFin();
            return new ResultadoProcesamiento(actualizado, ResultadoIntento.ACIERTO);
        }
        EstadoPartida actualizado = estadoActual.registrarFallo(letra).evaluarFin();
        return new ResultadoProcesamiento(actualizado, ResultadoIntento.FALLO);
    }

    private static boolean esLetraAlfabeticaValida(char letra) {
        return (letra >= 'A' && letra <= 'Z')
                || letra == 'Ñ'
                || letra == 'Á'
                || letra == 'É'
                || letra == 'Í'
                || letra == 'Ó'
                || letra == 'Ú'
                || letra == 'Ü';
    }
}

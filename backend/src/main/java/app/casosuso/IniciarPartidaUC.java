package app.casosuso;

import dominio.ConfiguracionJuego;
import dominio.EntradaDiccionario;
import dominio.EstadoPartida;
import dominio.PalabraOculta;
import app.dtos.Dificultad;
import java.io.IOException;
import java.util.List;
import java.util.Random;
import java.util.function.IntUnaryOperator;
import servicios.puertos.GeneradorAleatorio;
import servicios.puertos.Repositorio;

/**
 * Orquestador de los casos de uso US-02, US-07 y US-11: carga de palabras desde el puerto
 * {@link Repositorio}, filtrado estricto por {@link Dificultad}, seleccion aleatoria reproducible
 * mediante {@link GeneradorAleatorio} e inicializacion limpia de {@link EstadoPartida}.
 */
public final class IniciarPartidaUC {

    private final Repositorio<EntradaDiccionario, String> repositorioDiccionario;

    /**
     * Crea el orquestador con el puerto de diccionario inyectado (DIP).
     *
     * @param repositorioDiccionario puerto de acceso a las entradas del diccionario (no nulo)
     * @throws IllegalArgumentException si {@code repositorioDiccionario} es nulo
     */
    public IniciarPartidaUC(Repositorio<EntradaDiccionario, String> repositorioDiccionario) {
        if (repositorioDiccionario == null) {
            throw new IllegalArgumentException("repositorioDiccionario no puede ser nulo");
        }
        this.repositorioDiccionario = repositorioDiccionario;
    }

    /**
     * Obtiene todas las entradas del diccionario que pertenecen estrictamente a la dificultad indicada (US-07).
     *
     * @param dificultad dificultad activa para el filtrado (no nula)
     * @return lista inmutable de entradas filtradas por dificultad
     * @throws IllegalArgumentException si {@code dificultad} es nula
     * @throws IllegalStateException si ocurre un error de entrada/salida al leer el diccionario
     */
    public List<EntradaDiccionario> listarPorDificultad(Dificultad dificultad) {
        if (dificultad == null) {
            throw new IllegalArgumentException("La dificultad no puede ser nula");
        }
        try {
            return repositorioDiccionario.listarTodos().stream()
                    .filter(entrada -> entrada.dificultad() == dificultad)
                    .toList();
        } catch (IOException ex) {
            throw new IllegalStateException("No fue posible leer el diccionario de palabras", ex);
        }
    }

    /**
     * Selecciona una entrada del diccionario filtrada por dificultad usando el puerto
     * {@link GeneradorAleatorio} configurable por semilla (US-07, US-11).
     *
     * @param dificultad dificultad activa (no nula)
     * @param generador puerto de generacion aleatoria (no nulo)
     * @return entrada seleccionada perteneciente a {@code dificultad}
     * @throws IllegalArgumentException si {@code dificultad} o {@code generador} son nulos
     * @throws IllegalStateException si no existen palabras para esa dificultad o falla la lectura
     */
    public EntradaDiccionario seleccionarPalabra(Dificultad dificultad, GeneradorAleatorio generador) {
        if (generador == null) {
            throw new IllegalArgumentException("generador no puede ser nulo");
        }
        return seleccionarConIndice(dificultad, generador::siguienteEntero);
    }

    /**
     * Selecciona una palabra acorde a la dificultad y semilla de {@code configuracion}
     * e inicializa un nuevo {@link EstadoPartida} limpio en {@code EN_CURSO} (US-02).
     *
     * @param configuracion configuracion vigente de la sesion (no nula)
     * @return nuevo estado de partida limpio en {@code EN_CURSO}
     * @throws IllegalArgumentException si {@code configuracion} es nula
     * @throws IllegalStateException si no existen palabras para la dificultad activa o falla la lectura
     */
    public EstadoPartida ejecutar(ConfiguracionJuego configuracion) {
        validarConfiguracion(configuracion);
        Random random = configuracion.semilla().map(Random::new).orElseGet(Random::new);
        return ejecutar(configuracion, random);
    }

    /**
     * Selecciona una palabra acorde a la dificultad vigente empleando la instancia {@link Random} provista
     * e inicializa un nuevo {@link EstadoPartida} (US-02, US-07, US-11).
     *
     * @param configuracion configuracion vigente de la sesion (no nula)
     * @param generadorAleatorio instancia de {@link Random} para la seleccion (no nula)
     * @return nuevo estado de partida limpio en {@code EN_CURSO}
     * @throws IllegalArgumentException si {@code configuracion} o {@code generadorAleatorio} son nulos
     * @throws IllegalStateException si no existen palabras para la dificultad activa o falla la lectura
     */
    public EstadoPartida ejecutar(ConfiguracionJuego configuracion, Random generadorAleatorio) {
        validarConfiguracion(configuracion);
        if (generadorAleatorio == null) {
            throw new IllegalArgumentException("generadorAleatorio no puede ser nulo");
        }
        Dificultad dificultadActiva = configuracion.dificultad();
        EntradaDiccionario seleccionada = seleccionarConIndice(dificultadActiva, generadorAleatorio::nextInt);
        return EstadoPartida.iniciar(new PalabraOculta(seleccionada.palabra()), dificultadActiva);
    }

    /**
     * Selecciona una palabra acorde a la dificultad vigente empleando el puerto {@link GeneradorAleatorio}
     * configurable por semilla e inicializa un nuevo {@link EstadoPartida} (US-02, US-07, US-11).
     *
     * @param configuracion configuracion vigente de la sesion (no nula)
     * @param generador puerto de generacion aleatoria configurable por semilla (no nulo)
     * @return nuevo estado de partida limpio en {@code EN_CURSO}
     * @throws IllegalArgumentException si {@code configuracion} o {@code generador} son nulos
     * @throws IllegalStateException si no existen palabras para la dificultad activa o falla la lectura
     */
    public EstadoPartida ejecutar(ConfiguracionJuego configuracion, GeneradorAleatorio generador) {
        validarConfiguracion(configuracion);
        Dificultad dificultadActiva = configuracion.dificultad();
        EntradaDiccionario seleccionada = seleccionarPalabra(dificultadActiva, generador);
        return EstadoPartida.iniciar(new PalabraOculta(seleccionada.palabra()), dificultadActiva);
    }

    private EntradaDiccionario seleccionarConIndice(Dificultad dificultad, IntUnaryOperator selectorIndice) {
        List<EntradaDiccionario> candidatas = listarPorDificultad(dificultad);
        if (candidatas.isEmpty()) {
            throw new IllegalStateException(
                    "El diccionario no contiene palabras para la dificultad " + dificultad);
        }
        return candidatas.get(selectorIndice.applyAsInt(candidatas.size()));
    }

    private static void validarConfiguracion(ConfiguracionJuego configuracion) {
        if (configuracion == null) {
            throw new IllegalArgumentException("La configuracion no puede ser nula");
        }
    }
}

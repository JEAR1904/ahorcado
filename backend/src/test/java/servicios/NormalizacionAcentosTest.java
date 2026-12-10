package servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dominio.ConfiguracionJuego;
import dominio.EntradaDiccionario;
import dominio.EstadoPartida;
import dominio.NormalizadorAcentos;
import dominio.PalabraOculta;
import app.dtos.Dificultad;
import app.dtos.EstadoJuego;
import app.dtos.ResultadoIntento;
import app.dtos.ServicioJuego;
import app.dtos.VistaPartida;
import infraestructura.GeneradorAleatorioSemilla;
import infraestructura.RepositorioDiccionarioMemoria;
import infraestructura.RepositorioPuntuacionesCsv;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import app.casosuso.ConfigurarDificultadUC;
import app.casosuso.ConfigurarJuegoUC;
import app.casosuso.GestionarPuntuacionesUC;
import app.casosuso.IniciarPartidaUC;
import app.casosuso.ProcesarIntentoLetraUC;
import servicios.puertos.Repositorio;

/**
 * Pruebas unitarias TDD para la historia US-08 (CP-19 y CP-20):
 * normalizacion configurable de acentos en entrada y palabra secreta,
 * preservando la grafia original y la identidad propia de la letra Ñ.
 */
class NormalizacionAcentosTest {

    private ServicioJuego crearServicioConPalabra(String palabra, boolean normalizarAcentos) {
        Repositorio<EntradaDiccionario, String> repo = new RepositorioDiccionarioMemoria(
                List.of(new EntradaDiccionario(Dificultad.MEDIA, palabra)));
        ServicioJuego servicio = JuegoAhorcado.conDiccionario(repo);
        servicio.setNormalizarAcentos(normalizarAcentos);
        servicio.nuevaPartida();
        return servicio;
    }

    @Test
    @DisplayName("Configuracion US-08: La normalizacion de acentos inicia activa y puede alternarse")
    void configuracionInicialYAlternanciaDeNormalizacion() {
        ServicioJuego servicio = new JuegoAhorcado();

        assertTrue(servicio.isNormalizarAcentos());

        servicio.setNormalizarAcentos(false);
        assertFalse(servicio.isNormalizarAcentos());

        servicio.setNormalizarAcentos(true);
        assertTrue(servicio.isNormalizarAcentos());
    }

    @Test
    @DisplayName("CP-19: Con normalizacion ON, palabra ARBOL y letra A retorna ACIERTO y revela A con tilde")
    void normalizacionOnRevelaLetraAcentuadaConservandoTilde() {
        ServicioJuego servicio = crearServicioConPalabra("ÁRBOL", true);

        ResultadoIntento resultado = servicio.intentarLetra("A");
        VistaPartida vista = servicio.vistaActual();

        assertEquals(ResultadoIntento.ACIERTO, resultado);
        assertEquals("Á _ _ _ _", vista.progreso());
        assertEquals(1, vista.aciertos());
        assertEquals(7, vista.intentosRestantes());
        assertEquals(0, vista.fallos());
        assertTrue(vista.letrasFalladas().isEmpty());
        assertEquals(EstadoJuego.EN_CURSO, vista.estado());
        assertEquals("", vista.palabraSecreta());
    }

    @Test
    @DisplayName("CP-19: Con normalizacion ON, palabra CODIGO y letra o revela vocal acentuada y base")
    void normalizacionOnRevelaMultiplesVocalesConYSinTildeYControlaRepetida() {
        ServicioJuego servicio = crearServicioConPalabra("CÓDIGO", true);

        ResultadoIntento resultado = servicio.intentarLetra("o");
        VistaPartida vista = servicio.vistaActual();

        assertEquals(ResultadoIntento.ACIERTO, resultado);
        assertEquals("_ Ó _ _ _ O", vista.progreso());
        assertEquals(2, vista.aciertos());
        assertEquals(7, vista.intentosRestantes());
        assertTrue(vista.letrasFalladas().isEmpty());

        assertEquals(ResultadoIntento.REPETIDA, servicio.intentarLetra("Ó"));
        assertEquals(7, servicio.vistaActual().intentosRestantes());
        assertEquals("_ Ó _ _ _ O", servicio.vistaActual().progreso());
    }

    @Test
    @DisplayName("CP-19: Con normalizacion ON, soporta equivalencia inversa al ingresar A con tilde en CASA")
    void normalizacionOnSoportaEquivalenciaInversa() {
        ServicioJuego servicio = crearServicioConPalabra("CASA", true);

        ResultadoIntento resultado = servicio.intentarLetra("Á");
        VistaPartida vista = servicio.vistaActual();

        assertEquals(ResultadoIntento.ACIERTO, resultado);
        assertEquals("_ A _ A", vista.progreso());
        assertEquals(2, vista.aciertos());
        assertEquals(7, vista.intentosRestantes());
        assertTrue(vista.letrasFalladas().isEmpty());

        assertEquals(ResultadoIntento.REPETIDA, servicio.intentarLetra("a"));
        assertEquals(7, servicio.vistaActual().intentosRestantes());
    }

    @Test
    @DisplayName("CP-19: Con normalizacion ON, soporta todas las vocales acentuadas y dieresis U")
    void normalizacionOnSoportaTodasLasVocalesAcentuadasYDieresis() {
        ServicioJuego servicioMusica = crearServicioConPalabra("MÚSICA", true);
        assertEquals(ResultadoIntento.ACIERTO, servicioMusica.intentarLetra("u"));
        assertEquals("_ Ú _ _ _ _", servicioMusica.vistaActual().progreso());

        ServicioJuego servicioMedico = crearServicioConPalabra("MÉDICO", true);
        assertEquals(ResultadoIntento.ACIERTO, servicioMedico.intentarLetra("e"));
        assertEquals("_ É _ _ _ _", servicioMedico.vistaActual().progreso());

        ServicioJuego servicioDieresis = crearServicioConPalabra("CIGÜEÑA", true);
        assertEquals(ResultadoIntento.ACIERTO, servicioDieresis.intentarLetra("u"));
        assertEquals("_ _ _ Ü _ _ _", servicioDieresis.vistaActual().progreso());
        assertEquals(7, servicioDieresis.vistaActual().intentosRestantes());
    }

    @Test
    @DisplayName("CP-19: Con normalizacion ON, la letra Ñ conserva su identidad propia (Ñ != N)")
    void normalizacionOnPreservaIdentidadDeLaLetraEnie() {
        ServicioJuego servicioNino = crearServicioConPalabra("NIÑO", true);

        assertEquals(ResultadoIntento.ACIERTO, servicioNino.intentarLetra("n"));
        assertEquals("N _ _ _", servicioNino.vistaActual().progreso());
        assertEquals(1, servicioNino.vistaActual().aciertos());

        assertEquals(ResultadoIntento.ACIERTO, servicioNino.intentarLetra("ñ"));
        assertEquals("N _ Ñ _", servicioNino.vistaActual().progreso());
        assertEquals(2, servicioNino.vistaActual().aciertos());
        assertEquals(7, servicioNino.vistaActual().intentosRestantes());

        ServicioJuego servicioAno = crearServicioConPalabra("AÑO", true);
        assertEquals(ResultadoIntento.FALLO, servicioAno.intentarLetra("N"));
        assertEquals("_ _ _", servicioAno.vistaActual().progreso());
        assertEquals(6, servicioAno.vistaActual().intentosRestantes());
    }

    @Test
    @DisplayName("CP-19: Completar palabra acentuada sin tildes con normalizacion ON gana y revela grafia original")
    void victoriaEnPalabraAcentuadaConNormalizacionOn() {
        ServicioJuego servicio = crearServicioConPalabra("ÁRBOL", true);

        for (String letra : List.of("a", "r", "b", "o", "l")) {
            assertEquals(ResultadoIntento.ACIERTO, servicio.intentarLetra(letra));
        }

        VistaPartida vistaFinal = servicio.vistaActual();
        assertEquals(EstadoJuego.GANADA, vistaFinal.estado());
        assertEquals("Á R B O L", vistaFinal.progreso());
        assertEquals("ÁRBOL", vistaFinal.palabraSecreta());
        assertEquals(7, vistaFinal.intentosRestantes());
    }

    @Test
    @DisplayName("CP-20: Con normalizacion OFF, palabra ARBOL y letra A retorna FALLO y resta 1 intento")
    void normalizacionOffEvaluaAComoFalloFrenteAAcentuada() {
        ServicioJuego servicio = crearServicioConPalabra("ÁRBOL", false);

        ResultadoIntento resultadoFallo = servicio.intentarLetra("A");
        VistaPartida vistaTrasFallo = servicio.vistaActual();

        assertEquals(ResultadoIntento.FALLO, resultadoFallo);
        assertEquals("_ _ _ _ _", vistaTrasFallo.progreso());
        assertEquals(0, vistaTrasFallo.aciertos());
        assertEquals(6, vistaTrasFallo.intentosRestantes());
        assertEquals(1, vistaTrasFallo.fallos());
        assertEquals(List.of('A'), vistaTrasFallo.letrasFalladas());

        ResultadoIntento resultadoAcierto = servicio.intentarLetra("Á");
        VistaPartida vistaTrasAcierto = servicio.vistaActual();

        assertEquals(ResultadoIntento.ACIERTO, resultadoAcierto);
        assertEquals("Á _ _ _ _", vistaTrasAcierto.progreso());
        assertEquals(1, vistaTrasAcierto.aciertos());
        assertEquals(6, vistaTrasAcierto.intentosRestantes());
    }

    @Test
    @DisplayName("CP-20: Con normalizacion OFF, ingresar A con tilde en CASA retorna FALLO y resta 1 intento")
    void normalizacionOffEvaluaInversaComoFallo() {
        ServicioJuego servicio = crearServicioConPalabra("CASA", false);

        ResultadoIntento resultadoFallo = servicio.intentarLetra("Á");
        VistaPartida vistaTrasFallo = servicio.vistaActual();

        assertEquals(ResultadoIntento.FALLO, resultadoFallo);
        assertEquals("_ _ _ _", vistaTrasFallo.progreso());
        assertEquals(0, vistaTrasFallo.aciertos());
        assertEquals(6, vistaTrasFallo.intentosRestantes());
        assertEquals(List.of('Á'), vistaTrasFallo.letrasFalladas());

        assertEquals(ResultadoIntento.ACIERTO, servicio.intentarLetra("A"));
        assertEquals("_ A _ A", servicio.vistaActual().progreso());
        assertEquals(6, servicio.vistaActual().intentosRestantes());
    }

    @Test
    @DisplayName("Dominio y orquestador US-08: NormalizadorAcentos, ConfigurarJuegoUC y validaciones nulas")
    void validacionesDominioYOrquestadorConfigurarJuego() {
        assertEquals('A', NormalizadorAcentos.normalizar('á'));
        assertEquals('E', NormalizadorAcentos.normalizar('É'));
        assertEquals('I', NormalizadorAcentos.normalizar('í'));
        assertEquals('O', NormalizadorAcentos.normalizar('Ó'));
        assertEquals('U', NormalizadorAcentos.normalizar('ü'));
        assertEquals('Ñ', NormalizadorAcentos.normalizar('ñ'));
        assertEquals('\u0301', NormalizadorAcentos.normalizar('\u0301'));
        assertTrue(NormalizadorAcentos.sonEquivalentes('a', 'Á', true));
        assertFalse(NormalizadorAcentos.sonEquivalentes('a', 'Á', false));
        assertFalse(NormalizadorAcentos.sonEquivalentes('n', 'ñ', true));

        ConfigurarJuegoUC uc = new ConfigurarJuegoUC();
        ConfiguracionJuego base = ConfiguracionJuego.porDefecto();
        ConfiguracionJuego desactivada = uc.configurarNormalizacionAcentos(base, false);
        assertTrue(uc.estaNormalizacionAcentosActiva(base));
        assertFalse(uc.estaNormalizacionAcentosActiva(desactivada));
        assertEquals(Dificultad.FACIL, desactivada.conDificultad(Dificultad.FACIL).dificultad());
        assertFalse(desactivada.conDificultad(Dificultad.FACIL).normalizarAcentos());

        assertThrows(IllegalArgumentException.class, () -> uc.configurarNormalizacionAcentos(null, true));
        assertThrows(IllegalArgumentException.class, () -> uc.estaNormalizacionAcentosActiva(null));

        ProcesarIntentoLetraUC procesarUC = new ProcesarIntentoLetraUC();
        EstadoPartida estado = EstadoPartida.iniciar(new PalabraOculta("ÁRBOL"), Dificultad.MEDIA);
        assertEquals(ResultadoIntento.ACIERTO, procesarUC.ejecutar(estado, "a").resultado());

        Repositorio<EntradaDiccionario, String> repo = new RepositorioDiccionarioMemoria(
                List.of(new EntradaDiccionario(Dificultad.MEDIA, "ÁRBOL")));
        assertThrows(IllegalArgumentException.class, () -> new JuegoAhorcado.Dependencias(
                new ConfigurarDificultadUC(),
                null,
                new IniciarPartidaUC(repo),
                new ProcesarIntentoLetraUC(),
                new GestionarPuntuacionesUC(new RepositorioPuntuacionesCsv()),
                new GeneradorAleatorioSemilla()));
    }
}

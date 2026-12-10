package servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dominio.EntradaDiccionario;
import dominio.EstadoPartida;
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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import app.casosuso.ConfigurarDificultadUC;
import app.casosuso.ConfigurarJuegoUC;
import app.casosuso.GestionarPuntuacionesUC;
import app.casosuso.IniciarPartidaUC;
import app.casosuso.ProcesarIntentoLetraUC;
import servicios.puertos.Repositorio;

/**
 * Pruebas unitarias TDD para la historia US-03 (CP-06 a CP-09):
 * validacion de letras, revelado de posiciones multiples, repetidas y entradas invalidas.
 */
class ProcesarIntentoLetraTest {

    private ServicioJuego crearServicioConPalabra(String palabra) {
        Repositorio<EntradaDiccionario, String> repo = new RepositorioDiccionarioMemoria(
                List.of(new EntradaDiccionario(Dificultad.MEDIA, palabra)));
        ServicioJuego servicio = JuegoAhorcado.conDiccionario(repo);
        servicio.nuevaPartida();
        return servicio;
    }

    @Test
    @DisplayName("CP-06: Acierto multiple e insensible a mayusculas revela _ A _ A y conserva intentos")
    void aciertoMultipleInsensibleAMayusculas() {
        ServicioJuego servicio = crearServicioConPalabra("CASA");

        ResultadoIntento resultado = servicio.intentarLetra("a");
        VistaPartida vista = servicio.vistaActual();

        assertEquals(ResultadoIntento.ACIERTO, resultado);
        assertEquals("_ A _ A", vista.progreso());
        assertEquals(2, vista.aciertos());
        assertEquals(7, vista.intentosRestantes());
        assertEquals(0, vista.fallos());
        assertEquals(List.of('A'), vista.letrasUsadas());
        assertTrue(vista.letrasFalladas().isEmpty());
        assertEquals(EstadoJuego.EN_CURSO, vista.estado());
        assertEquals("", vista.palabraSecreta());
    }

    @Test
    @DisplayName("CP-06: Acepta la letra Ñ en minuscula o mayuscula como entrada alfabetica valida")
    void aciertoConLetraEnie() {
        ServicioJuego servicio = crearServicioConPalabra("NIÑO");

        ResultadoIntento resultado = servicio.intentarLetra("ñ");
        VistaPartida vista = servicio.vistaActual();

        assertEquals(ResultadoIntento.ACIERTO, resultado);
        assertEquals("_ _ Ñ _", vista.progreso());
        assertEquals(1, vista.aciertos());
        assertEquals(7, vista.intentosRestantes());
        assertEquals(List.of('Ñ'), vista.letrasUsadas());
        assertTrue(vista.letrasFalladas().isEmpty());
        assertEquals("", vista.palabraSecreta());
    }

    @Test
    @DisplayName("CP-07: Fallo de letra inexistente mantiene mascara, resta 1 intento y registra descarte")
    void falloDeLetraInexistenteDescuentaIntentoYRegistraDescarte() {
        ServicioJuego servicio = crearServicioConPalabra("CASA");

        ResultadoIntento primerFallo = servicio.intentarLetra("Z");
        VistaPartida vistaTrasZ = servicio.vistaActual();

        assertEquals(ResultadoIntento.FALLO, primerFallo);
        assertEquals("_ _ _ _", vistaTrasZ.progreso());
        assertEquals(0, vistaTrasZ.aciertos());
        assertEquals(6, vistaTrasZ.intentosRestantes());
        assertEquals(1, vistaTrasZ.fallos());
        assertEquals(List.of('Z'), vistaTrasZ.letrasUsadas());
        assertEquals(List.of('Z'), vistaTrasZ.letrasFalladas());
        assertEquals(EstadoJuego.EN_CURSO, vistaTrasZ.estado());
        assertEquals("", vistaTrasZ.palabraSecreta());

        ResultadoIntento segundoFallo = servicio.intentarLetra("x");
        VistaPartida vistaTrasX = servicio.vistaActual();

        assertEquals(ResultadoIntento.FALLO, segundoFallo);
        assertEquals(5, vistaTrasX.intentosRestantes());
        assertEquals(List.of('Z', 'X'), vistaTrasX.letrasUsadas());
        assertEquals(List.of('Z', 'X'), vistaTrasX.letrasFalladas());
    }

    @Test
    @DisplayName("CP-08: Ingresar letra repetida (acertada o fallada) retorna REPETIDA sin penalizacion")
    void letraRepetidaNoPenalizaIntentosNiDuplicaHistorial() {
        ServicioJuego servicio = crearServicioConPalabra("CASA");

        assertEquals(ResultadoIntento.ACIERTO, servicio.intentarLetra("A"));
        assertEquals(ResultadoIntento.REPETIDA, servicio.intentarLetra("A"));
        assertEquals(ResultadoIntento.REPETIDA, servicio.intentarLetra("a"));

        VistaPartida vistaTrasA = servicio.vistaActual();
        assertEquals("_ A _ A", vistaTrasA.progreso());
        assertEquals(2, vistaTrasA.aciertos());
        assertEquals(7, vistaTrasA.intentosRestantes());
        assertEquals(List.of('A'), vistaTrasA.letrasUsadas());
        assertTrue(vistaTrasA.letrasFalladas().isEmpty());

        assertEquals(ResultadoIntento.FALLO, servicio.intentarLetra("Z"));
        assertEquals(ResultadoIntento.REPETIDA, servicio.intentarLetra("z"));

        VistaPartida vistaTrasZ = servicio.vistaActual();
        assertEquals(6, vistaTrasZ.intentosRestantes());
        assertEquals(List.of('A', 'Z'), vistaTrasZ.letrasUsadas());
        assertEquals(List.of('Z'), vistaTrasZ.letrasFalladas());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"7", "@", "AB", " ", "  ", "-", "_", "A1"})
    @DisplayName("CP-09: Entradas no alfabeticas, multicaracter, vacias o nulas retornan INVALIDA sin efectos")
    void entradaInvalidaRetornaInvalidaSinAlterarEstado(String entradaInvalida) {
        ServicioJuego servicio = crearServicioConPalabra("CASA");

        ResultadoIntento resultado = servicio.intentarLetra(entradaInvalida);
        VistaPartida vista = servicio.vistaActual();

        assertEquals(ResultadoIntento.INVALIDA, resultado);
        assertEquals("_ _ _ _", vista.progreso());
        assertEquals(0, vista.aciertos());
        assertEquals(7, vista.intentosRestantes());
        assertEquals(0, vista.fallos());
        assertTrue(vista.letrasUsadas().isEmpty());
        assertTrue(vista.letrasFalladas().isEmpty());
        assertEquals(EstadoJuego.EN_CURSO, vista.estado());
        assertEquals("", vista.palabraSecreta());
    }

    @Test
    @DisplayName("Ciclo de vida: intentarLetra sin partida iniciada lanza IllegalStateException")
    void intentarLetraSinPartidaLanzaIllegalStateException() {
        ServicioJuego servicio = new JuegoAhorcado();

        assertThrows(IllegalStateException.class, () -> servicio.intentarLetra("A"));
    }

    @Test
    @DisplayName("Ciclo de vida: intentarLetra en partida ya terminada retorna PARTIDA_TERMINADA sin cambios")
    void intentarLetraEnPartidaTerminadaRetornaPartidaTerminada() {
        Repositorio<EntradaDiccionario, String> repo = new RepositorioDiccionarioMemoria(
                List.of(new EntradaDiccionario(Dificultad.MEDIA, "CASA")));
        EstadoPartida partidaTerminada = new EstadoPartida(
                new PalabraOculta("SOL"),
                Dificultad.DIFICIL,
                0,
                List.of('X', 'Z', 'Q', 'W', 'K'),
                List.of('X', 'Z', 'Q', 'W', 'K'),
                EstadoJuego.PERDIDA,
                0);
        ServicioJuego servicio = JuegoAhorcado.conEstadoInicial(new IniciarPartidaUC(repo), partidaTerminada);

        ResultadoIntento resultado = servicio.intentarLetra("S");
        VistaPartida vista = servicio.vistaActual();

        assertEquals(ResultadoIntento.PARTIDA_TERMINADA, resultado);
        assertEquals(EstadoJuego.PERDIDA, vista.estado());
        assertEquals(0, vista.intentosRestantes());
        assertEquals(List.of('X', 'Z', 'Q', 'W', 'K'), vista.letrasUsadas());
    }

    @Test
    @DisplayName("Validaciones de orquestador: ResultadoProcesamiento y Dependencias rechazan nulos")
    void validacionesDeOrquestadorYConstructor() {
        EstadoPartida estado = EstadoPartida.iniciar(new PalabraOculta("CASA"), Dificultad.MEDIA);
        assertThrows(IllegalArgumentException.class,
                () -> new ProcesarIntentoLetraUC.ResultadoProcesamiento(null, ResultadoIntento.ACIERTO));
        assertThrows(IllegalArgumentException.class,
                () -> new ProcesarIntentoLetraUC.ResultadoProcesamiento(estado, null));

        Repositorio<EntradaDiccionario, String> repo = new RepositorioDiccionarioMemoria(
                List.of(new EntradaDiccionario(Dificultad.MEDIA, "CASA")));
        assertThrows(IllegalArgumentException.class, () -> new JuegoAhorcado.Dependencias(
                new ConfigurarDificultadUC(),
                new ConfigurarJuegoUC(),
                new IniciarPartidaUC(repo),
                null,
                new GestionarPuntuacionesUC(new RepositorioPuntuacionesCsv()),
                new GeneradorAleatorioSemilla()));
    }
}

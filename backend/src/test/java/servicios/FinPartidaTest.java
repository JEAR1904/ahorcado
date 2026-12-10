package servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
import infraestructura.RepositorioDiccionarioMemoria;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import app.casosuso.ProcesarIntentoLetraUC;
import servicios.puertos.Repositorio;

/**
 * Pruebas unitarias TDD para la historia US-04 (CP-10 y CP-11):
 * deteccion automatica de victoria y derrota, revelacion de palabraSecreta,
 * calculo de puntaje y proteccion contra intentos posteriores al cierre.
 */
class FinPartidaTest {

    private ServicioJuego crearServicioConPalabra(Dificultad dificultad, String palabra) {
        Repositorio<EntradaDiccionario, String> repo = new RepositorioDiccionarioMemoria(
                List.of(new EntradaDiccionario(dificultad, palabra)));
        ServicioJuego servicio = JuegoAhorcado.conDiccionario(repo);
        servicio.setDificultad(dificultad);
        servicio.nuevaPartida();
        return servicio;
    }

    @Test
    @DisplayName("CP-10: Descubrir SOL con intentos >= 1 cambia a GANADA, revela palabra y calcula puntaje")
    void victoriaAlDescubrirUltimaLetraEnMedia() {
        ServicioJuego servicio = crearServicioConPalabra(Dificultad.MEDIA, "SOL");

        assertEquals(ResultadoIntento.ACIERTO, servicio.intentarLetra("S"));
        VistaPartida trasS = servicio.vistaActual();
        assertEquals(EstadoJuego.EN_CURSO, trasS.estado());
        assertFalse(trasS.terminada());
        assertEquals("", trasS.palabraSecreta());
        assertEquals(0, trasS.puntaje());

        assertEquals(ResultadoIntento.ACIERTO, servicio.intentarLetra("O"));
        VistaPartida trasO = servicio.vistaActual();
        assertEquals(EstadoJuego.EN_CURSO, trasO.estado());
        assertEquals("", trasO.palabraSecreta());
        assertEquals(0, trasO.puntaje());

        assertEquals(ResultadoIntento.ACIERTO, servicio.intentarLetra("L"));
        VistaPartida finalVista = servicio.vistaActual();

        assertEquals(EstadoJuego.GANADA, finalVista.estado());
        assertTrue(finalVista.terminada());
        assertEquals("S O L", finalVista.progreso());
        assertEquals(3, finalVista.aciertos());
        assertEquals(7, finalVista.intentosRestantes());
        assertEquals("SOL", finalVista.palabraSecreta());
        // Formula ERS: Math.round((7 * 100 + 3 * 20) * 1.5) = 1140
        assertEquals(1140, finalVista.puntaje());
    }

    @Test
    @DisplayName("CP-10: Victoria con el ultimo intento restante (>= 1) calcula puntaje segun dificultad")
    void victoriaConUltimoIntentoRestanteYMultiplicadoresDeDificultad() {
        // DIFICIL: 5 intentos, 4 fallos -> 1 intento restante, palabra SOL (3 letras), mult 2.0 => 320
        ServicioJuego dificil = crearServicioConPalabra(Dificultad.DIFICIL, "SOL");
        for (String fallo : List.of("A", "B", "C", "D")) {
            assertEquals(ResultadoIntento.FALLO, dificil.intentarLetra(fallo));
        }
        assertEquals(1, dificil.vistaActual().intentosRestantes());
        assertEquals(EstadoJuego.EN_CURSO, dificil.vistaActual().estado());
        assertEquals("", dificil.vistaActual().palabraSecreta());

        dificil.intentarLetra("S");
        dificil.intentarLetra("O");
        dificil.intentarLetra("L");

        VistaPartida vistaDificil = dificil.vistaActual();
        assertEquals(EstadoJuego.GANADA, vistaDificil.estado());
        assertEquals(1, vistaDificil.intentosRestantes());
        assertEquals("SOL", vistaDificil.palabraSecreta());
        assertEquals(320, vistaDificil.puntaje());

        // FACIL: 10 intentos, 2 fallos -> 8 intentos restantes, palabra SOL (3 letras), mult 1.0 => 860
        ServicioJuego facil = crearServicioConPalabra(Dificultad.FACIL, "SOL");
        facil.intentarLetra("A");
        facil.intentarLetra("B");
        facil.intentarLetra("S");
        facil.intentarLetra("O");
        facil.intentarLetra("L");

        VistaPartida vistaFacil = facil.vistaActual();
        assertEquals(EstadoJuego.GANADA, vistaFacil.estado());
        assertEquals(8, vistaFacil.intentosRestantes());
        assertEquals("SOL", vistaFacil.palabraSecreta());
        assertEquals(860, vistaFacil.puntaje());

        // MEDIA: 7 intentos, 2 fallos -> 5 intentos restantes, palabra JAVA (4 letras), mult 1.5 => 870
        ServicioJuego media = crearServicioConPalabra(Dificultad.MEDIA, "JAVA");
        media.intentarLetra("Z");
        media.intentarLetra("X");
        media.intentarLetra("J");
        media.intentarLetra("A");
        media.intentarLetra("V");

        VistaPartida vistaMedia = media.vistaActual();
        assertEquals(EstadoJuego.GANADA, vistaMedia.estado());
        assertEquals(5, vistaMedia.intentosRestantes());
        assertEquals("JAVA", vistaMedia.palabraSecreta());
        assertEquals(870, vistaMedia.puntaje());
    }

    @Test
    @DisplayName("CP-11: Fallar hasta 0 intentos cambia a PERDIDA y revela palabraSecreta solo al final")
    void derrotaAlAgotarTodosLosIntentos() {
        ServicioJuego servicio = crearServicioConPalabra(Dificultad.MEDIA, "SOL");
        List<String> fallosPrevios = List.of("A", "B", "C", "D", "E", "F");

        for (String letra : fallosPrevios) {
            assertEquals(ResultadoIntento.FALLO, servicio.intentarLetra(letra));
            VistaPartida enCurso = servicio.vistaActual();
            assertEquals(EstadoJuego.EN_CURSO, enCurso.estado());
            assertFalse(enCurso.terminada());
            assertEquals("", enCurso.palabraSecreta());
            assertEquals(0, enCurso.puntaje());
        }

        assertEquals(1, servicio.vistaActual().intentosRestantes());

        assertEquals(ResultadoIntento.FALLO, servicio.intentarLetra("G"));
        VistaPartida vistaDerrota = servicio.vistaActual();

        assertEquals(EstadoJuego.PERDIDA, vistaDerrota.estado());
        assertTrue(vistaDerrota.terminada());
        assertEquals(0, vistaDerrota.intentosRestantes());
        assertEquals(7, vistaDerrota.fallos());
        assertEquals("_ _ _", vistaDerrota.progreso());
        assertEquals("SOL", vistaDerrota.palabraSecreta());
        assertEquals(0, vistaDerrota.puntaje());
    }

    @Test
    @DisplayName("CP-11: Derrota tras aciertos parciales conserva progreso y revela palabraSecreta")
    void derrotaTrasAciertosParcialesConservaProgresoYRevelaPalabra() {
        ServicioJuego servicio = crearServicioConPalabra(Dificultad.DIFICIL, "SOL");

        assertEquals(ResultadoIntento.ACIERTO, servicio.intentarLetra("S"));
        for (String fallo : List.of("A", "B", "C", "D", "E")) {
            assertEquals(ResultadoIntento.FALLO, servicio.intentarLetra(fallo));
        }

        VistaPartida vistaDerrota = servicio.vistaActual();
        assertEquals(EstadoJuego.PERDIDA, vistaDerrota.estado());
        assertEquals("S _ _", vistaDerrota.progreso());
        assertEquals(1, vistaDerrota.aciertos());
        assertEquals(0, vistaDerrota.intentosRestantes());
        assertEquals("SOL", vistaDerrota.palabraSecreta());
        assertEquals(0, vistaDerrota.puntaje());
    }

    @Test
    @DisplayName("Caso borde: Intentar letras cuando la partida esta GANADA no altera estado ni intentos")
    void intentosPosterioresEnPartidaGanadaNoAlteranEstado() {
        ServicioJuego servicio = crearServicioConPalabra(Dificultad.MEDIA, "SOL");
        servicio.intentarLetra("S");
        servicio.intentarLetra("O");
        servicio.intentarLetra("L");
        VistaPartida snapshotGanada = servicio.vistaActual();

        assertEquals(ResultadoIntento.PARTIDA_TERMINADA, servicio.intentarLetra("A"));
        assertEquals(ResultadoIntento.PARTIDA_TERMINADA, servicio.intentarLetra("S"));
        assertEquals(ResultadoIntento.PARTIDA_TERMINADA, servicio.intentarLetra("7"));

        VistaPartida trasIntentos = servicio.vistaActual();
        assertEquals(EstadoJuego.GANADA, trasIntentos.estado());
        assertEquals(snapshotGanada.intentosRestantes(), trasIntentos.intentosRestantes());
        assertEquals(snapshotGanada.progreso(), trasIntentos.progreso());
        assertEquals(snapshotGanada.letrasUsadas(), trasIntentos.letrasUsadas());
        assertEquals(snapshotGanada.letrasFalladas(), trasIntentos.letrasFalladas());
        assertEquals(snapshotGanada.palabraSecreta(), trasIntentos.palabraSecreta());
        assertEquals(snapshotGanada.puntaje(), trasIntentos.puntaje());
    }

    @Test
    @DisplayName("Caso borde: Intentar letras cuando la partida esta PERDIDA no altera estado ni intentos")
    void intentosPosterioresEnPartidaPerdidaNoAlteranEstado() {
        ServicioJuego servicio = crearServicioConPalabra(Dificultad.DIFICIL, "SOL");
        for (String fallo : List.of("A", "B", "C", "D", "E")) {
            servicio.intentarLetra(fallo);
        }
        VistaPartida snapshotPerdida = servicio.vistaActual();

        assertEquals(ResultadoIntento.PARTIDA_TERMINADA, servicio.intentarLetra("S"));
        assertEquals(ResultadoIntento.PARTIDA_TERMINADA, servicio.intentarLetra("Z"));
        assertEquals(ResultadoIntento.PARTIDA_TERMINADA, servicio.intentarLetra(""));

        VistaPartida trasIntentos = servicio.vistaActual();
        assertEquals(EstadoJuego.PERDIDA, trasIntentos.estado());
        assertEquals(0, trasIntentos.intentosRestantes());
        assertEquals(snapshotPerdida.progreso(), trasIntentos.progreso());
        assertEquals(snapshotPerdida.letrasUsadas(), trasIntentos.letrasUsadas());
        assertEquals(snapshotPerdida.letrasFalladas(), trasIntentos.letrasFalladas());
        assertEquals(snapshotPerdida.palabraSecreta(), trasIntentos.palabraSecreta());
        assertEquals(0, trasIntentos.puntaje());
    }

    @Test
    @DisplayName("Orquestador US-04: ProcesarIntentoLetraUC evalua transicion directa a GANADA y rechaza estado nulo")
    void validacionesDeOrquestadorProcesarIntentoYFinPartida() {
        ProcesarIntentoLetraUC procesarUC = new ProcesarIntentoLetraUC();
        assertThrows(IllegalStateException.class, () -> procesarUC.ejecutar(null, "A"));

        EstadoPartida estado = EstadoPartida.iniciar(new PalabraOculta("SOL"), Dificultad.MEDIA);
        estado = procesarUC.ejecutar(estado, "S").nuevoEstado();
        estado = procesarUC.ejecutar(estado, "O").nuevoEstado();
        ProcesarIntentoLetraUC.ResultadoProcesamiento finalizacion = procesarUC.ejecutar(estado, "L");

        assertEquals(ResultadoIntento.ACIERTO, finalizacion.resultado());
        assertEquals(EstadoJuego.GANADA, finalizacion.nuevoEstado().estado());
        assertEquals("SOL", finalizacion.nuevoEstado().aVistaPartida().palabraSecreta());
        assertEquals(1140, finalizacion.nuevoEstado().puntaje());
    }
}

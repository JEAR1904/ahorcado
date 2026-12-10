package dtos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import app.dtos.Dificultad;
import app.dtos.EstadoJuego;
import app.dtos.Puntuacion;
import app.dtos.ResultadoIntento;
import app.dtos.VistaPartida;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias de los contratos inmutables y enumerados del paquete {@code app.dtos}.
 */
class ContratosDtoTest {

    @Test
    @DisplayName("Dificultad expone intentos (10/7/5), nombres y multiplicadores (1.0/1.5/2.0)")
    void dificultadValoresYMultiplicadores() {
        assertEquals(3, Dificultad.values().length);
        assertEquals("Fácil", Dificultad.FACIL.getNombre());
        assertEquals(10, Dificultad.FACIL.getIntentos());
        assertEquals(1.0, Dificultad.FACIL.getMultiplicador());

        assertEquals("Media", Dificultad.MEDIA.getNombre());
        assertEquals(7, Dificultad.MEDIA.getIntentos());
        assertEquals(1.5, Dificultad.MEDIA.getMultiplicador());

        assertEquals("Difícil", Dificultad.DIFICIL.getNombre());
        assertEquals(5, Dificultad.DIFICIL.getIntentos());
        assertEquals(2.0, Dificultad.DIFICIL.getMultiplicador());
    }

    @Test
    @DisplayName("EstadoJuego y ResultadoIntento contienen todas las constantes definidas en ERS")
    void enumsEstadoYResultado() {
        assertEquals(List.of(EstadoJuego.EN_CURSO, EstadoJuego.GANADA, EstadoJuego.PERDIDA),
                List.of(EstadoJuego.values()));
        assertEquals(List.of(
                ResultadoIntento.ACIERTO,
                ResultadoIntento.FALLO,
                ResultadoIntento.REPETIDA,
                ResultadoIntento.INVALIDA,
                ResultadoIntento.PARTIDA_TERMINADA),
                List.of(ResultadoIntento.values()));
    }

    @Test
    @DisplayName("VistaPartida oculta palabraSecreta en EN_CURSO y protege listas contra mutacion")
    void vistaPartidaEnCursoOcultaPalabraYEsInmutable() {
        List<Character> usadas = new ArrayList<>(List.of('A', 'Z'));
        List<Character> falladas = new ArrayList<>(List.of('Z'));

        VistaPartida vista = new VistaPartida(
                "_ A _ A", 6, 7, 2, usadas, falladas,
                EstadoJuego.EN_CURSO, Dificultad.MEDIA, "CASA", 0);

        usadas.add('X');
        falladas.add('X');

        assertEquals("", vista.palabraSecreta());
        assertEquals(1, vista.fallos());
        assertFalse(vista.terminada());
        assertEquals(2, vista.aciertos());
        assertEquals(0, vista.puntaje());
        assertEquals(List.of('A', 'Z'), vista.letrasUsadas());
        assertEquals(List.of('Z'), vista.letrasFalladas());
        assertThrows(UnsupportedOperationException.class, () -> vista.letrasUsadas().add('B'));
        assertThrows(UnsupportedOperationException.class, () -> vista.letrasFalladas().add('B'));
    }

    @Test
    @DisplayName("VistaPartida revela palabraSecreta en GANADA/PERDIDA y maneja null como cadena vacia")
    void vistaPartidaTerminadaRevelaPalabra() {
        VistaPartida ganada = new VistaPartida(
                "S O L", 5, 7, 3, List.of('S', 'O', 'L'), List.of(),
                EstadoJuego.GANADA, Dificultad.MEDIA, "SOL", 840);
        assertTrue(ganada.terminada());
        assertEquals("SOL", ganada.palabraSecreta());
        assertEquals(840, ganada.puntaje());

        VistaPartida perdida = new VistaPartida(
                "_ _ _", 0, 5, 0, List.of('Z'), List.of('Z'),
                EstadoJuego.PERDIDA, Dificultad.DIFICIL, null, 0);
        assertTrue(perdida.terminada());
        assertEquals(5, perdida.fallos());
        assertEquals("", perdida.palabraSecreta());
    }

    @Test
    @DisplayName("VistaPartida rechaza rangos invalidos y valores nulos con IllegalArgumentException")
    void vistaPartidaValidaciones() {
        assertThrows(IllegalArgumentException.class, () -> new VistaPartida(
                "_", 0, 0, 0, List.of(), List.of(), EstadoJuego.EN_CURSO, Dificultad.MEDIA, "", 0));
        assertThrows(IllegalArgumentException.class, () -> new VistaPartida(
                "_", -1, 7, 0, List.of(), List.of(), EstadoJuego.EN_CURSO, Dificultad.MEDIA, "", 0));
        assertThrows(IllegalArgumentException.class, () -> new VistaPartida(
                "_", 8, 7, 0, List.of(), List.of(), EstadoJuego.EN_CURSO, Dificultad.MEDIA, "", 0));
        assertThrows(IllegalArgumentException.class, () -> new VistaPartida(
                "_", 7, 7, -1, List.of(), List.of(), EstadoJuego.EN_CURSO, Dificultad.MEDIA, "", 0));
        assertThrows(IllegalArgumentException.class, () -> new VistaPartida(
                "_", 7, 7, 0, List.of(), List.of(), EstadoJuego.EN_CURSO, Dificultad.MEDIA, "", -10));
        assertThrows(IllegalArgumentException.class, () -> new VistaPartida(
                null, 7, 7, 0, List.of(), List.of(), EstadoJuego.EN_CURSO, Dificultad.MEDIA, "", 0));
        assertThrows(IllegalArgumentException.class, () -> new VistaPartida(
                "_", 7, 7, 0, null, List.of(), EstadoJuego.EN_CURSO, Dificultad.MEDIA, "", 0));
        assertThrows(IllegalArgumentException.class, () -> new VistaPartida(
                "_", 7, 7, 0, List.of(), null, EstadoJuego.EN_CURSO, Dificultad.MEDIA, "", 0));
        assertThrows(IllegalArgumentException.class, () -> new VistaPartida(
                "_", 7, 7, 0, List.of(), List.of(), null, Dificultad.MEDIA, "", 0));
        assertThrows(IllegalArgumentException.class, () -> new VistaPartida(
                "_", 7, 7, 0, List.of(), List.of(), EstadoJuego.EN_CURSO, null, "", 0));
    }

    @Test
    @DisplayName("Puntuacion almacena esquema CSV y rechaza datos invalidos con IllegalArgumentException")
    void puntuacionValidaEInvariantes() {
        Puntuacion registro = new Puntuacion("Jugador1", "JAVA", Dificultad.MEDIA, 5, 870);

        assertEquals("Jugador1", registro.nombre());
        assertEquals("JAVA", registro.palabra());
        assertEquals(Dificultad.MEDIA, registro.dificultad());
        assertEquals(5, registro.intentosRestantes());
        assertEquals(870, registro.puntos());

        assertThrows(IllegalArgumentException.class,
                () -> new Puntuacion(null, "JAVA", Dificultad.MEDIA, 5, 870));
        assertThrows(IllegalArgumentException.class,
                () -> new Puntuacion("  ", "JAVA", Dificultad.MEDIA, 5, 870));
        assertThrows(IllegalArgumentException.class,
                () -> new Puntuacion("Jugador1", null, Dificultad.MEDIA, 5, 870));
        assertThrows(IllegalArgumentException.class,
                () -> new Puntuacion("Jugador1", "", Dificultad.MEDIA, 5, 870));
        assertThrows(IllegalArgumentException.class,
                () -> new Puntuacion("Jugador1", "JAVA", null, 5, 870));
        assertThrows(IllegalArgumentException.class,
                () -> new Puntuacion("Jugador1", "JAVA", Dificultad.MEDIA, -1, 870));
        assertThrows(IllegalArgumentException.class,
                () -> new Puntuacion("Jugador1", "JAVA", Dificultad.MEDIA, 5, -1));
    }
}

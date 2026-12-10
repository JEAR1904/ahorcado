package dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import app.dtos.Dificultad;
import app.dtos.EstadoJuego;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias de dominio para {@link CalculadoraPuntaje} y {@link EstadoPartida#evaluarFin()} (US-04).
 */
class CalculadoraPuntajeTest {

    @Test
    @DisplayName("CalculadoraPuntaje aplica la formula ERS §3.3 para FACIL, MEDIA y DIFICIL")
    void calculaPuntajeExactoPorDificultad() {
        assertEquals(860, CalculadoraPuntaje.calcular(8, 3, Dificultad.FACIL));
        assertEquals(870, CalculadoraPuntaje.calcular(5, 4, Dificultad.MEDIA));
        assertEquals(1140, CalculadoraPuntaje.calcular(7, 3, Dificultad.MEDIA));
        assertEquals(320, CalculadoraPuntaje.calcular(1, 3, Dificultad.DIFICIL));
    }

    @Test
    @DisplayName("CalculadoraPuntaje rechaza dificultad nula, intentos negativos o longitud no positiva")
    void rechazaParametrosInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> CalculadoraPuntaje.calcular(5, 4, null));
        assertThrows(IllegalArgumentException.class, () -> CalculadoraPuntaje.calcular(-1, 4, Dificultad.MEDIA));
        assertThrows(IllegalArgumentException.class, () -> CalculadoraPuntaje.calcular(5, 0, Dificultad.MEDIA));
        assertThrows(IllegalArgumentException.class, () -> CalculadoraPuntaje.calcular(5, -3, Dificultad.DIFICIL));
    }

    @Test
    @DisplayName("EstadoPartida.evaluarFin transiciona a GANADA, PERDIDA o permanece sin cambios segun reglas")
    void evaluarFinDeDominioCubriendoTodosLosEstados() {
        EstadoPartida enCurso = EstadoPartida.iniciar(new PalabraOculta("SOL"), Dificultad.MEDIA);
        assertSame(enCurso, enCurso.evaluarFin());

        EstadoPartida completa = enCurso
                .registrarAcierto('S')
                .registrarAcierto('O')
                .registrarAcierto('L');
        EstadoPartida ganada = completa.evaluarFin();
        assertEquals(EstadoJuego.GANADA, ganada.estado());
        assertEquals(1140, ganada.puntaje());
        assertEquals("SOL", ganada.aVistaPartida().palabraSecreta());
        assertSame(ganada, ganada.evaluarFin());

        EstadoPartida sinIntentosConPalabraCompleta = new EstadoPartida(
                completa.palabraOculta(),
                Dificultad.DIFICIL,
                0,
                List.of('S', 'O', 'L'),
                List.of(),
                EstadoJuego.EN_CURSO,
                0);
        EstadoPartida perdida = sinIntentosConPalabraCompleta.evaluarFin();
        assertEquals(EstadoJuego.PERDIDA, perdida.estado());
        assertEquals(0, perdida.puntaje());
        assertSame(perdida, perdida.evaluarFin());
    }
}

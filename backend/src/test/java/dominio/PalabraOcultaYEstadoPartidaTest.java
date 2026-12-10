package dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import app.dtos.Dificultad;
import app.dtos.EstadoJuego;
import app.dtos.VistaPartida;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias de dominio para {@link EntradaDiccionario}, {@link PalabraOculta}
 * y {@link EstadoPartida} (US-02 y US-03: CP-04 a CP-09).
 */
class PalabraOcultaYEstadoPartidaTest {

    @Test
    @DisplayName("CP-04: PalabraOculta enmascara cada letra de JAVA con guiones bajos y 0 aciertos")
    void palabraOcultaEnmascaraLetras() {
        PalabraOculta palabra = new PalabraOculta("  java ");

        assertEquals("JAVA", palabra.textoOriginal());
        assertEquals("_ _ _ _", palabra.progreso());
        assertEquals(0, palabra.aciertos());
        assertEquals(4, palabra.longitudLetras());
        assertFalse(palabra.estaCompleta());
    }

    @Test
    @DisplayName("CP-05: PalabraOculta preserva espacios visibles sin ocultarlos con guiones")
    void palabraOcultaPreservaEspaciosVisibles() {
        PalabraOculta frase = new PalabraOculta("LA CASA");

        assertEquals("LA CASA", frase.textoOriginal());
        assertEquals("_ _   _ _ _ _", frase.progreso());
        assertEquals(0, frase.aciertos());
        assertEquals(6, frase.longitudLetras());
        assertFalse(frase.estaCompleta());
    }

    @Test
    @DisplayName("CP-06 y CP-07: PalabraOculta revela todas las posiciones de forma inmutable")
    void palabraOcultaRevelaPosicionesDeFormaInmutable() {
        PalabraOculta original = new PalabraOculta("CASA");

        assertTrue(original.contieneLetra('a'));
        assertFalse(original.contieneLetra('z'));

        PalabraOculta revelada = original.revelarLetra('a');
        assertEquals("_ _ _ _", original.progreso());
        assertEquals("_ A _ A", revelada.progreso());
        assertEquals(2, revelada.aciertos());
        assertFalse(revelada.estaCompleta());

        assertSame(revelada, revelada.revelarLetra('A'));
        assertSame(revelada, revelada.revelarLetra('Z'));

        PalabraOculta completa = revelada.revelarLetra('c').revelarLetra('s');
        assertEquals("C A S A", completa.progreso());
        assertEquals(4, completa.aciertos());
        assertTrue(completa.estaCompleta());
    }

    @Test
    @DisplayName("PalabraOculta y EntradaDiccionario rechazan valores nulos, vacios o sin letras")
    void validacionesPalabraOcultaYEntradaDiccionario() {
        assertThrows(IllegalArgumentException.class, () -> new PalabraOculta(null));
        assertThrows(IllegalArgumentException.class, () -> new PalabraOculta("   "));
        assertThrows(IllegalArgumentException.class, () -> new PalabraOculta("12345"));

        EntradaDiccionario entrada = new EntradaDiccionario(Dificultad.MEDIA, " java ");
        assertEquals(Dificultad.MEDIA, entrada.dificultad());
        assertEquals("JAVA", entrada.palabra());

        assertThrows(IllegalArgumentException.class, () -> new EntradaDiccionario(null, "JAVA"));
        assertThrows(IllegalArgumentException.class, () -> new EntradaDiccionario(Dificultad.FACIL, null));
        assertThrows(IllegalArgumentException.class, () -> new EntradaDiccionario(Dificultad.FACIL, "  "));
    }

    @Test
    @DisplayName("CP-04: EstadoPartida.iniciar genera VistaPartida EN_CURSO con palabraSecreta vacia")
    void estadoPartidaInicialOcultaPalabraSecreta() {
        PalabraOculta palabra = new PalabraOculta("JAVA");
        EstadoPartida estado = EstadoPartida.iniciar(palabra, Dificultad.MEDIA);

        VistaPartida vista = estado.aVistaPartida();
        assertEquals("_ _ _ _", vista.progreso());
        assertEquals(7, vista.intentosRestantes());
        assertEquals(7, vista.intentosMaximos());
        assertEquals(0, vista.aciertos());
        assertEquals(0, vista.fallos());
        assertTrue(vista.letrasUsadas().isEmpty());
        assertTrue(vista.letrasFalladas().isEmpty());
        assertEquals(EstadoJuego.EN_CURSO, vista.estado());
        assertEquals(Dificultad.MEDIA, vista.dificultad());
        assertEquals("", vista.palabraSecreta());
        assertEquals(0, vista.puntaje());
    }

    @Test
    @DisplayName("CP-06 a CP-08: EstadoPartida registra aciertos y fallos inmutablemente y valida estado")
    void estadoPartidaRegistraAciertosYFallos() {
        EstadoPartida inicial = EstadoPartida.iniciar(new PalabraOculta("CASA"), Dificultad.MEDIA);

        EstadoPartida trasAcierto = inicial.registrarAcierto('a');
        assertFalse(inicial.yaFueUsada('A'));
        assertTrue(trasAcierto.yaFueUsada('a'));
        assertEquals("_ A _ A", trasAcierto.aVistaPartida().progreso());
        assertEquals(7, trasAcierto.intentosRestantes());
        assertEquals(List.of('A'), trasAcierto.letrasUsadas());
        assertTrue(trasAcierto.letrasFalladas().isEmpty());

        EstadoPartida trasFallo = trasAcierto.registrarFallo('z');
        assertTrue(trasFallo.yaFueUsada('Z'));
        assertEquals(6, trasFallo.intentosRestantes());
        assertEquals(List.of('A', 'Z'), trasFallo.letrasUsadas());
        assertEquals(List.of('Z'), trasFallo.letrasFalladas());

        EstadoPartida terminada = new EstadoPartida(
                new PalabraOculta("SOL"), Dificultad.DIFICIL, 0, List.of(), List.of(), EstadoJuego.PERDIDA, 0);
        assertThrows(IllegalStateException.class, () -> terminada.registrarAcierto('S'));
        assertThrows(IllegalStateException.class, () -> terminada.registrarFallo('Z'));
    }

    @Test
    @DisplayName("EstadoPartida revela palabraSecreta al finalizar y protege inmutabilidad de listas")
    void estadoPartidaFinalizadaYValidaciones() {
        PalabraOculta palabra = new PalabraOculta("SOL");
        List<Character> usadas = new ArrayList<>(List.of('Z'));
        List<Character> falladas = new ArrayList<>(List.of('Z'));

        EstadoPartida perdida = new EstadoPartida(
                palabra, Dificultad.DIFICIL, 0, usadas, falladas, EstadoJuego.PERDIDA, 0);
        usadas.add('X');
        falladas.add('X');

        VistaPartida vista = perdida.aVistaPartida();
        assertEquals("SOL", vista.palabraSecreta());
        assertEquals(EstadoJuego.PERDIDA, vista.estado());
        assertEquals(List.of('Z'), vista.letrasUsadas());
        assertEquals(List.of('Z'), vista.letrasFalladas());

        assertThrows(IllegalArgumentException.class, () -> EstadoPartida.iniciar(null, Dificultad.MEDIA));
        assertThrows(IllegalArgumentException.class, () -> EstadoPartida.iniciar(palabra, null));
        assertThrows(IllegalArgumentException.class, () -> new EstadoPartida(
                palabra, Dificultad.DIFICIL, -1, List.of(), List.of(), EstadoJuego.EN_CURSO, 0));
        assertThrows(IllegalArgumentException.class, () -> new EstadoPartida(
                palabra, Dificultad.DIFICIL, 6, List.of(), List.of(), EstadoJuego.EN_CURSO, 0));
        assertThrows(IllegalArgumentException.class, () -> new EstadoPartida(
                palabra, Dificultad.DIFICIL, 5, null, List.of(), EstadoJuego.EN_CURSO, 0));
        assertThrows(IllegalArgumentException.class, () -> new EstadoPartida(
                palabra, Dificultad.DIFICIL, 5, List.of(), null, EstadoJuego.EN_CURSO, 0));
        assertThrows(IllegalArgumentException.class, () -> new EstadoPartida(
                palabra, Dificultad.DIFICIL, 5, List.of(), List.of(), null, 0));
        assertThrows(IllegalArgumentException.class, () -> new EstadoPartida(
                palabra, Dificultad.DIFICIL, 5, List.of(), List.of(), EstadoJuego.EN_CURSO, -1));
    }
}

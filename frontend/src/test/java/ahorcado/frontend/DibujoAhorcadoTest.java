package ahorcado.frontend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import app.dtos.Dificultad;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import resources.DibujoAhorcado;
import views.PantallaPartida;

/**
 * Pruebas del dibujo ASCII (US-05, tarea #29).
 */
class DibujoAhorcadoTest {

    @Test
    @DisplayName("CP-14: sin fallos solo se dibuja la horca, sin partes del cuerpo")
    void cp14SinFallosSoloHorca() {
        String dibujo = DibujoAhorcado.dibujar(0, 7);

        assertEquals(0, DibujoAhorcado.etapa(0, 7));
        assertTrue(dibujo.contains("+---+"));
        assertFalse(dibujo.contains("O"));
        assertFalse(dibujo.contains("/"));
    }

    @Test
    @DisplayName("CP-14: cada fallo hace avanzar (o mantener) el dibujo, nunca retroceder")
    void cp14ElDibujoAvanzaConCadaFallo() {
        for (int maximos : new int[] {10, 7, 5}) {
            int anterior = 0;
            for (int fallos = 0; fallos <= maximos; fallos++) {
                int etapa = DibujoAhorcado.etapa(fallos, maximos);
                assertTrue(etapa >= anterior, "retrocedio con " + fallos + " de " + maximos);
                anterior = etapa;
            }
        }
    }

    @Test
    @DisplayName("CP-14: en Dificil (5 intentos), 1 fallo avanza de horca vacia a cabeza dibujada")
    void cp14DificilUnFalloDibujaCabeza() {
        String[] lineas = DibujoAhorcado.dibujar(1, 5).split("\n");

        assertEquals(0, DibujoAhorcado.etapa(0, 5));
        assertEquals(1, DibujoAhorcado.etapa(1, 5));
        assertEquals("  O   |", lineas[2]);
        assertEquals("      |", lineas[3]);
    }

    @Test
    @DisplayName("CP-14: en cualquier dificultad el primer fallo ya muestra la cabeza")
    void cp14PrimerFalloMuestraCabeza() {
        assertTrue(DibujoAhorcado.dibujar(1, 10).contains("O"));
        assertTrue(DibujoAhorcado.dibujar(1, 7).contains("O"));
    }

    @Test
    @DisplayName("CP-15: sin intentos restantes el muñeco esta completo")
    void cp15SinIntentosDibujoCompleto() {
        String dibujo = DibujoAhorcado.dibujar(7, 7);

        assertEquals(DibujoAhorcado.PARTES, DibujoAhorcado.etapa(7, 7));
        assertTrue(dibujo.contains("  O   |"));
        assertTrue(dibujo.contains(" /|\\  |"));
        assertTrue(dibujo.contains(" / \\  |"));
    }

    @Test
    @DisplayName("CP-15: con un intento restante el muñeco aun no esta completo")
    void cp15UnIntentoRestanteNoEstaCompleto() {
        for (int maximos : new int[] {10, 7, 5}) {
            assertTrue(DibujoAhorcado.etapa(maximos - 1, maximos) < DibujoAhorcado.PARTES);
        }
    }

    @Test
    @DisplayName("Los fallos fuera de rango se acotan entre 0 y el maximo")
    void fallosFueraDeRangoSeAcotan() {
        assertEquals(0, DibujoAhorcado.etapa(-3, 7));
        assertEquals(DibujoAhorcado.PARTES, DibujoAhorcado.etapa(20, 7));
    }

    @Test
    @DisplayName("Intentos maximos invalidos lanzan excepcion")
    void maximosInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> DibujoAhorcado.dibujar(0, 0));
    }

    @Test
    @DisplayName("La pantalla de partida muestra la horca vacia al inicio y el muñeco completo al perder")
    void pantallaDePartidaMuestraDibujo() {
        FakeServicioJuego servicio = new FakeServicioJuego("CASA");
        servicio.setDificultad(Dificultad.DIFICIL);
        Pantallas pantalla = new Pantallas("B\nD\nE\nF\nG\n");
        new PantallaPartida(pantalla.consola(), servicio).jugar();

        assertTrue(pantalla.salida().contains("  +---+"));
        assertTrue(pantalla.salida().contains(" /|\\  |"));
        assertTrue(pantalla.salida().contains(" / \\  |"));
    }

    @Test
    @DisplayName("El dibujo siempre tiene 7 lineas")
    void dibujoTieneSieteLineas() {
        assertEquals(7, DibujoAhorcado.dibujar(3, 7).split("\n").length);
    }
}

package ahorcado.frontend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import app.dtos.Dificultad;
import app.dtos.EstadoJuego;
import app.dtos.ResultadoIntento;
import app.dtos.VistaPartida;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import resources.MensajesPartida;
import resources.MenuPrincipal;
import views.PantallaPartida;

/**
 * Pruebas de la pantalla de juego y de los mensajes de victoria y derrota (US-04, tarea #22).
 */
class PantallaPartidaTest {

    private final FakeServicioJuego servicio = new FakeServicioJuego("CASA");

    private String jugar(String letras) {
        Pantallas pantalla = new Pantallas(letras);
        new PantallaPartida(pantalla.consola(), servicio).jugar();
        return pantalla.salida();
    }

    @Test
    @DisplayName("Al iniciar se ve la palabra en guiones, los intentos y ninguna letra usada")
    void inicioDePartida() {
        String salida = jugar("");

        assertTrue(salida.contains("La palabra tiene 4 letras."));
        assertTrue(salida.contains("Palabra: _ _ _ _"));
        assertTrue(salida.contains("Intentos: 7 / 7"));
        assertTrue(salida.contains("Letras usadas: (ninguna)"));
    }

    @Test
    @DisplayName("Victoria: al adivinar todas las letras se anuncia que gano")
    void victoria() {
        String salida = jugar("C\nE\nA\nS\nN\n");

        assertTrue(salida.contains("Palabra: C A S A"));
        assertTrue(salida.contains("¡GANASTE! Adivinaste la palabra CASA con 1 fallo(s)."));
    }

    @Test
    @DisplayName("Derrota: al quedarse sin intentos se anuncia que perdio y se revela la palabra")
    void derrota() {
        servicio.setDificultad(Dificultad.DIFICIL);
        String salida = jugar("B\nD\nE\nF\nG\nN\n");

        assertTrue(salida.contains("Intentos: 0 / 5"));
        assertTrue(salida.contains("PERDISTE. Te quedaste sin intentos. La palabra era CASA."));
    }

    @Test
    @DisplayName("Durante la partida se muestra el mensaje de cada intento")
    void mensajesDuranteLaPartida() {
        String salida = jugar("A\nA\n7\nZ\n");

        assertTrue(salida.contains("¡Bien! La letra está en la palabra."));
        assertTrue(salida.contains("Ya usaste esa letra. Prueba con otra."));
        assertTrue(salida.contains("Entrada no válida: escribe una sola letra (A-Z)."));
        assertTrue(salida.contains("La letra no está. Pierdes un intento."));
        assertTrue(salida.contains("Letras usadas: A, Z"));
    }

    @Test
    @DisplayName("Hay un mensaje distinto para cada resultado")
    void mensajeParaCadaResultado() {
        assertEquals("La partida ya terminó.", MensajesPartida.deResultado(ResultadoIntento.PARTIDA_TERMINADA));
        long distintos = Arrays.stream(ResultadoIntento.values()).map(MensajesPartida::deResultado).distinct().count();
        assertEquals(ResultadoIntento.values().length, (int) distintos);
    }

    @Test
    @DisplayName("Con la partida en curso no hay mensaje de fin")
    void sinFinEnCurso() {
        VistaPartida enCurso = new VistaPartida("_ _", 7, 7, 0, List.of(), List.of(),
                EstadoJuego.EN_CURSO, Dificultad.MEDIA, "", 0);

        assertEquals("La partida sigue en curso.", MensajesPartida.deFin(enCurso));
    }

    @Test
    @DisplayName("Desde el menu principal, la opcion 1 inicia una partida")
    void menuIniciaPartida() {
        ByteArrayOutputStream capturada = new ByteArrayOutputStream();
        new MenuPrincipal(new ByteArrayInputStream("1\nC\nA\nS\n6\n".getBytes(StandardCharsets.UTF_8)),
                new PrintStream(capturada, true, StandardCharsets.UTF_8), servicio).ejecutar();
        String salida = capturada.toString(StandardCharsets.UTF_8);

        assertTrue(salida.contains("¡GANASTE!"));
        assertFalse(salida.contains(MenuPrincipal.OPCION_NO_VALIDA));
        assertTrue(salida.contains(MenuPrincipal.DESPEDIDA));
    }
}

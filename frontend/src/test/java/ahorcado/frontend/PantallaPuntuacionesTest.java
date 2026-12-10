package ahorcado.frontend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import app.dtos.Dificultad;
import app.dtos.Puntuacion;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import resources.MenuPrincipal;
import views.PantallaPartida;
import views.PantallaPuntuaciones;

/**
 * Pruebas de la tabla Top 10 y del guardado al terminar (US-09, tarea #37).
 */
class PantallaPuntuacionesTest {

    private final FakeServicioJuego servicio = new FakeServicioJuego("CASA");

    @Test
    @DisplayName("Sin registros se muestra un aviso en lugar de la tabla")
    void tablaVacia() {
        String tabla = PantallaPuntuaciones.formatear(List.of());

        assertTrue(tabla.contains(PantallaPuntuaciones.TITULO));
        assertTrue(tabla.contains(PantallaPuntuaciones.SIN_REGISTROS));
    }

    @Test
    @DisplayName("La tabla muestra posicion, jugador, palabra, nivel, intentos restantes y puntos en el orden recibido")
    void tablaConRegistros() {
        String tabla = PantallaPuntuaciones.formatear(List.of(
                new Puntuacion("Ernesto", "CASA", Dificultad.DIFICIL, 4, 280),
                new Puntuacion("Un nombre muy largo de jugador", "GATO", Dificultad.FACIL, 2, 90)));
        String[] lineas = tabla.split("\\R");

        assertTrue(lineas[1].contains("Jugador"));
        assertTrue(lineas[2].startsWith("1"));
        assertTrue(lineas[2].contains("Ernesto") && lineas[2].contains("Difícil") && lineas[2].contains("280"));
        assertTrue(lineas[1].contains("Intentos") && lineas[1].contains("Puntos"));
        assertTrue(lineas[3].startsWith("2") && lineas[3].contains("90"));
        assertTrue(lineas[3].contains("Un nombre muy l") && !lineas[3].contains("Un nombre muy largo"));
    }

    @Test
    @DisplayName("Desde el menu principal, la opcion 3 muestra el Top 10")
    void menuMuestraTop10() {
        ByteArrayOutputStream capturada = new ByteArrayOutputStream();
        new MenuPrincipal(new ByteArrayInputStream("3\n6\n".getBytes(StandardCharsets.UTF_8)),
                new PrintStream(capturada, true, StandardCharsets.UTF_8), servicio).ejecutar();

        assertTrue(capturada.toString(StandardCharsets.UTF_8).contains(PantallaPuntuaciones.SIN_REGISTROS));
    }

    @Test
    @DisplayName("Al ganar y responder S, se guarda la puntuacion con el nombre y se muestra la tabla")
    void guardarAlTerminar() {
        Pantallas pantalla = new Pantallas("C\nA\nS\ns\n  Ernesto  \n");
        new PantallaPartida(pantalla.consola(), servicio).jugar();

        assertEquals(1, servicio.getGuardadas().size());
        assertEquals("Ernesto", servicio.getGuardadas().get(0).nombre());
        assertTrue(pantalla.salida().contains("Puntuación guardada."));
        assertTrue(pantalla.salida().contains("Ernesto"));
    }

    @Test
    @DisplayName("Al perder no se ofrece guardar la puntuacion (solo se registran victorias)")
    void alPerderNoSeOfreceGuardar() {
        servicio.setDificultad(Dificultad.DIFICIL);
        Pantallas pantalla = new Pantallas("B\nD\nE\nF\nG\nS\nErnesto\n");
        new PantallaPartida(pantalla.consola(), servicio).jugar();

        assertTrue(pantalla.salida().contains("PERDISTE"));
        assertFalse(pantalla.salida().contains("¿Guardar tu puntuación?"));
        assertTrue(servicio.getGuardadas().isEmpty());
    }

    @Test
    @DisplayName("Si responde N no se guarda nada")
    void noGuardar() {
        new PantallaPartida(new Pantallas("C\nA\nS\nN\n").consola(), servicio).jugar();

        assertTrue(servicio.getGuardadas().isEmpty());
    }

    @Test
    @DisplayName("Un nombre vacio se guarda como Anonimo")
    void nombreVacio() {
        new PantallaPartida(new Pantallas("C\nA\nS\nS\n\n").consola(), servicio).jugar();

        assertEquals("Anónimo", servicio.getGuardadas().get(0).nombre());
    }

    @Test
    @DisplayName("Si falla el archivo, se avisa sin cerrar el juego")
    void errorDeArchivo() {
        servicio.simularErrorDeArchivo();
        Pantallas pantalla = new Pantallas("C\nA\nS\nS\nErnesto\n");
        new PantallaPartida(pantalla.consola(), servicio).jugar();
        new PantallaPuntuaciones(pantalla.consola(), servicio).mostrar();

        assertTrue(pantalla.salida().contains("No se pudo guardar la puntuación: disco lleno"));
        assertTrue(pantalla.salida().contains("No se pudieron leer las puntuaciones: archivo dañado"));
    }
}

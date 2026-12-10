package ahorcado.frontend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import app.dtos.Dificultad;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import resources.MenuPrincipal;
import views.PantallaAyuda;

/**
 * Pruebas de la pantalla de Ayuda (US-10, tarea #41).
 */
class PantallaAyudaTest {

    private final FakeServicioJuego servicio = new FakeServicioJuego();

    private String usarMenu(String entrada) {
        ByteArrayOutputStream capturada = new ByteArrayOutputStream();
        new MenuPrincipal(new ByteArrayInputStream(entrada.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(capturada, true, StandardCharsets.UTF_8), servicio).ejecutar();
        return capturada.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("CP-24: al seleccionar Ayuda se imprimen reglas, dificultades y ejemplo")
    void cp24SeleccionarAyudaMuestraReglasDificultadesYEjemplo() {
        String salida = usarMenu("4\n\n6\n");

        assertTrue(salida.contains("=== AYUDA ==="));
        assertTrue(salida.contains("REGLAS"));
        assertTrue(salida.contains("Escribe UNA letra (A-Z)"));
        assertTrue(salida.contains("Fácil 10, Media 7, Difícil 5."));
        assertTrue(salida.contains("COMANDOS"));
        assertTrue(salida.contains("EJEMPLO DE PARTIDA"));
        assertTrue(salida.contains("C A S A"));
    }

    @Test
    @DisplayName("CP-25: al confirmar con Enter regresa al menu principal sin alterar el estado")
    void cp25ConfirmarRegresaAlMenuSinAlterarEstado() {
        servicio.setDificultad(Dificultad.DIFICIL);
        String salida = usarMenu("4\n\n6\n");

        assertTrue(salida.contains(PantallaAyuda.VOLVER));
        assertEquals(2, Pantallas.contar(salida, MenuPrincipal.TITULO));
        assertTrue(salida.contains(MenuPrincipal.DESPEDIDA));
        assertEquals(Dificultad.DIFICIL, servicio.getDificultad());
    }

    @Test
    @DisplayName("El texto de ayuda se arma con los intentos reales de cada dificultad")
    void textoUsaIntentosDeCadaDificultad() {
        String ayuda = PantallaAyuda.texto();
        for (Dificultad dificultad : Dificultad.values()) {
            assertTrue(ayuda.contains(dificultad.getNombre() + " " + dificultad.getIntentos()));
        }
    }
}

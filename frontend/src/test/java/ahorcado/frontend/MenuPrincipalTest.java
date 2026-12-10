package ahorcado.frontend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import resources.MenuPrincipal;
import resources.OpcionMenu;

/**
 * Pruebas del menu principal (US-01, tarea #14).
 */
class MenuPrincipalTest {

    /** Ejecuta el menu con la entrada indicada y regresa todo lo que imprimio. */
    private String ejecutarCon(String entradaSimulada) {
        ByteArrayInputStream entrada = new ByteArrayInputStream(entradaSimulada.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream capturada = new ByteArrayOutputStream();
        PrintStream salida = new PrintStream(capturada, true, StandardCharsets.UTF_8);
        new MenuPrincipal(entrada, salida).ejecutar();
        return capturada.toString(StandardCharsets.UTF_8);
    }

    private int contarApariciones(String texto, String buscado) {
        int total = 0;
        int indice = texto.indexOf(buscado);
        while (indice >= 0) {
            total++;
            indice = texto.indexOf(buscado, indice + buscado.length());
        }
        return total;
    }

    @Test
    @DisplayName("CP-01: al iniciar se muestran las 6 opciones numeradas")
    void cp01MostrarMenuAlIniciar() {
        String pantalla = ejecutarCon("6\n");

        assertTrue(pantalla.contains(MenuPrincipal.TITULO));
        assertTrue(pantalla.contains("1) Nueva partida"));
        assertTrue(pantalla.contains("2) Dificultad"));
        assertTrue(pantalla.contains("3) Puntuaciones"));
        assertTrue(pantalla.contains("4) Ayuda"));
        assertTrue(pantalla.contains("5) Configuración"));
        assertTrue(pantalla.contains("6) Salir"));
    }

    @Test
    @DisplayName("CP-01: el menu tiene al menos 5 opciones (criterio de aceptacion)")
    void cp01MenuTieneAlMenosCincoOpciones() {
        assertTrue(OpcionMenu.values().length >= 5);
        assertEquals(6, OpcionMenu.values().length);
    }

    @Test
    @DisplayName("CP-02: con '9' o 'abc' se muestra 'Opción no válida' y se vuelve a mostrar el menu")
    void cp02OpcionInvalida() {
        String pantalla = ejecutarCon("9\nabc\n6\n");

        assertEquals(2, contarApariciones(pantalla, MenuPrincipal.OPCION_NO_VALIDA));
        assertEquals(3, contarApariciones(pantalla, MenuPrincipal.TITULO));
    }

    @Test
    @DisplayName("CP-02: entradas no validas se rechazan")
    void cp02EntradasNoValidasSeRechazan() {
        assertEquals(Optional.empty(), OpcionMenu.desde("9"));
        assertEquals(Optional.empty(), OpcionMenu.desde("abc"));
        assertEquals(Optional.empty(), OpcionMenu.desde("0"));
        assertEquals(Optional.empty(), OpcionMenu.desde(""));
        assertEquals(Optional.empty(), OpcionMenu.desde(null));
    }

    @Test
    @DisplayName("CP-03: al elegir Salir la app termina con mensaje de despedida")
    void cp03Salir() {
        String pantalla = ejecutarCon("6\n");

        assertTrue(pantalla.contains(MenuPrincipal.DESPEDIDA));
        assertEquals(1, contarApariciones(pantalla, MenuPrincipal.TITULO));
    }

    @Test
    @DisplayName("Si se termina la entrada, la app sale con despedida")
    void finDeEntradaTerminaConDespedida() {
        String pantalla = ejecutarCon("");

        assertTrue(pantalla.contains(MenuPrincipal.DESPEDIDA));
    }

    @Test
    @DisplayName("Las opciones validas se reconocen aunque tengan espacios")
    void opcionesValidasConEspacios() {
        assertEquals(Optional.of(OpcionMenu.NUEVA_PARTIDA), OpcionMenu.desde("1"));
        assertEquals(Optional.of(OpcionMenu.SALIR), OpcionMenu.desde(" 6 "));
    }

    @Test
    @DisplayName("Una opcion distinta de Salir regresa al menu")
    void opcionDistintaDeSalirRegresaAlMenu() {
        String pantalla = ejecutarCon("1\n6\n");

        assertTrue(pantalla.contains("[Nueva partida]"));
        assertFalse(pantalla.contains(MenuPrincipal.OPCION_NO_VALIDA));
        assertEquals(2, contarApariciones(pantalla, MenuPrincipal.TITULO));
    }
}

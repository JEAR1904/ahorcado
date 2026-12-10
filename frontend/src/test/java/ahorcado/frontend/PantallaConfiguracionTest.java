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
import views.PantallaConfiguracion;

/**
 * Pruebas de Configuracion: acentos (US-08, tarea #34) y semilla (US-11, tarea #43).
 */
class PantallaConfiguracionTest {

    private final FakeServicioJuego servicio = new FakeServicioJuego();

    private String configurar(String entrada) {
        Pantallas pantalla = new Pantallas(entrada);
        new PantallaConfiguracion(pantalla.consola(), servicio).mostrar();
        return pantalla.salida();
    }

    @Test
    @DisplayName("Muestra el estado actual de acentos y semilla")
    void muestraEstadoActual() {
        String salida = configurar("3\n");

        assertTrue(salida.contains("1) Normalizar acentos (Á = A): ACTIVADO"));
        assertTrue(salida.contains("2) Semilla: aleatoria"));
        assertTrue(salida.contains("3) Volver"));
    }

    @Test
    @DisplayName("La opcion 1 activa y desactiva la normalizacion de acentos")
    void alternaAcentos() {
        String salida = configurar("1\n3\n");
        assertFalse(servicio.isNormalizarAcentos());
        assertTrue(salida.contains("Normalizar acentos: DESACTIVADO."));

        configurar("1\n3\n");
        assertTrue(servicio.isNormalizarAcentos());
    }

    @Test
    @DisplayName("La opcion 2 fija una semilla numerica")
    void fijaSemilla() {
        String salida = configurar("2\n42\n3\n");

        assertEquals(Optional.of(42L), servicio.getSemilla());
        assertTrue(salida.contains("Semilla fijada en 42."));
        assertTrue(salida.contains("2) Semilla: 42"));
    }

    @Test
    @DisplayName("Dejar la semilla vacia la quita (seleccion aleatoria)")
    void quitaSemilla() {
        servicio.setSemilla(7L);
        String salida = configurar("2\n\n3\n");

        assertEquals(Optional.empty(), servicio.getSemilla());
        assertTrue(salida.contains("Semilla quitada"));
    }

    @Test
    @DisplayName("Una semilla no numerica se rechaza y se conserva la anterior")
    void semillaInvalida() {
        servicio.setSemilla(7L);
        String salida = configurar("2\nabc\n3\n");

        assertEquals(Optional.of(7L), servicio.getSemilla());
        assertTrue(salida.contains("Semilla no válida"));
    }

    @Test
    @DisplayName("Una opcion invalida se avisa y el menu se repite; fin de entrada sale")
    void opcionInvalidaYFinDeEntrada() {
        String salida = configurar("9\n");

        assertTrue(salida.contains("Opción no válida. Escribe 1, 2 o 3."));
        assertEquals(2, Pantallas.contar(salida, "3) Volver"));
        configurar("2\n");
        assertEquals(Optional.empty(), servicio.getSemilla());
    }

    @Test
    @DisplayName("Desde el menu principal, la opcion 5 abre Configuracion")
    void menuAbreConfiguracion() {
        ByteArrayOutputStream capturada = new ByteArrayOutputStream();
        new MenuPrincipal(new ByteArrayInputStream("5\n1\n3\n6\n".getBytes(StandardCharsets.UTF_8)),
                new PrintStream(capturada, true, StandardCharsets.UTF_8), servicio).ejecutar();

        assertTrue(capturada.toString(StandardCharsets.UTF_8).contains("[Configuración]"));
        assertFalse(servicio.isNormalizarAcentos());
    }
}

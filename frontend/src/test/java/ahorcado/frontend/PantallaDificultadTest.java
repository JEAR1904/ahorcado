package ahorcado.frontend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ahorcado.frontend.app.bootstrap.App;
import app.dtos.Dificultad;
import app.dtos.ServicioJuego;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import resources.MenuPrincipal;
import resources.ServicioNoDisponible;
import views.PantallaDificultad;

/**
 * Pruebas del menu de dificultad (US-06, tarea #25) y de la conexion del menu con el servicio.
 */
class PantallaDificultadTest {

    private final FakeServicioJuego servicio = new FakeServicioJuego();

    private String elegir(String entrada) {
        Pantallas pantalla = new Pantallas(entrada);
        new PantallaDificultad(pantalla.consola(), servicio).mostrar();
        return pantalla.salida();
    }

    @Test
    @DisplayName("Muestra las tres dificultades con sus intentos y la actual")
    void muestraOpciones() {
        String salida = elegir("2\n");

        assertTrue(salida.contains("Dificultad actual: Media (7 intentos)"));
        assertTrue(salida.contains("1) Fácil (10 intentos)"));
        assertTrue(salida.contains("2) Media (7 intentos)"));
        assertTrue(salida.contains("3) Difícil (5 intentos)"));
    }

    @Test
    @DisplayName("Elegir 1 o 3 cambia la dificultad en el backend")
    void eleccionValidaCambiaDificultad() {
        assertTrue(elegir("1\n").contains("Dificultad cambiada a Fácil (10 intentos)."));
        assertEquals(Dificultad.FACIL, servicio.getDificultad());

        elegir(" 3 \n");
        assertEquals(Dificultad.DIFICIL, servicio.getDificultad());
    }

    @Test
    @DisplayName("Una opcion invalida se rechaza y la dificultad no cambia")
    void opcionInvalidaNoCambia() {
        assertTrue(elegir("4\n").contains("Opción no válida. Se mantiene Media (7 intentos)."));
        elegir("abc\n");
        elegir("");
        assertEquals(Dificultad.MEDIA, servicio.getDificultad());
    }

    @Test
    @DisplayName("Convierte las opciones 1, 2 y 3 y rechaza las demas")
    void desdeOpcion() {
        assertEquals(Optional.of(Dificultad.FACIL), PantallaDificultad.desdeOpcion("1"));
        assertEquals(Optional.of(Dificultad.MEDIA), PantallaDificultad.desdeOpcion("2"));
        assertEquals(Optional.of(Dificultad.DIFICIL), PantallaDificultad.desdeOpcion("3"));
        assertEquals(Optional.empty(), PantallaDificultad.desdeOpcion("0"));
        assertEquals(Optional.empty(), PantallaDificultad.desdeOpcion(null));
    }

    @Test
    @DisplayName("Desde el menu principal, la opcion 2 abre la pantalla de dificultad")
    void menuAbrePantallaDificultad() {
        ByteArrayOutputStream capturada = new ByteArrayOutputStream();
        new MenuPrincipal(new ByteArrayInputStream("2\n3\n6\n".getBytes(StandardCharsets.UTF_8)),
                new PrintStream(capturada, true, StandardCharsets.UTF_8), servicio).ejecutar();

        assertTrue(capturada.toString(StandardCharsets.UTF_8).contains("[Dificultad]"));
        assertEquals(Dificultad.DIFICIL, servicio.getDificultad());
    }

    @Test
    @DisplayName("Sin backend conectado, el menu avisa y sigue funcionando")
    void sinBackendAvisaYSigue() {
        ByteArrayOutputStream capturada = new ByteArrayOutputStream();
        new MenuPrincipal(new ByteArrayInputStream("2\n6\n".getBytes(StandardCharsets.UTF_8)),
                new PrintStream(capturada, true, StandardCharsets.UTF_8)).ejecutar();
        String salida = capturada.toString(StandardCharsets.UTF_8);

        assertTrue(salida.contains(ServicioNoDisponible.MENSAJE));
        assertTrue(salida.contains(MenuPrincipal.DESPEDIDA));
    }

    @Test
    @DisplayName("El servicio no disponible avisa en todas sus operaciones")
    void servicioNoDisponibleAvisaEnTodo() {
        ServicioNoDisponible nada = new ServicioNoDisponible();
        assertThrows(IllegalStateException.class, nada::nuevaPartida);
        assertThrows(IllegalStateException.class, () -> nada.intentarLetra("a"));
        assertThrows(IllegalStateException.class, nada::vistaActual);
        assertThrows(IllegalStateException.class, nada::getDificultad);
        assertThrows(IllegalStateException.class, () -> nada.setDificultad(Dificultad.FACIL));
        assertThrows(IllegalStateException.class, nada::isNormalizarAcentos);
        assertThrows(IllegalStateException.class, () -> nada.setNormalizarAcentos(true));
        assertThrows(IllegalStateException.class, nada::getSemilla);
        assertThrows(IllegalStateException.class, () -> nada.setSemilla(1L));
        assertThrows(IllegalStateException.class, () -> nada.guardarPuntuacion("x"));
        assertThrows(IllegalStateException.class, nada::obtenerTop10);
    }

    @Test
    @DisplayName("Si el backend registro su servicio por SPI, App carga la implementacion real")
    void appConBackendCargaServicioSpi() {
        ServicioJuego cargado = App.cargarServicio();
        assertNotNull(cargado);
        assertFalse(cargado instanceof ServicioNoDisponible);
    }

    @Test
    @DisplayName("Si el backend no registro su servicio, App usa el servicio no disponible")
    void appSinBackendUsaServicioNoDisponible() {
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        ClassLoader sinProveedorSpi = new ClassLoader(original) {
            @Override
            public Enumeration<URL> getResources(String name) throws IOException {
                if ("META-INF/services/app.dtos.ServicioJuego".equals(name)) {
                    return Collections.emptyEnumeration();
                }
                return super.getResources(name);
            }
        };
        try {
            Thread.currentThread().setContextClassLoader(sinProveedorSpi);
            assertTrue(App.cargarServicio() instanceof ServicioNoDisponible);
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}

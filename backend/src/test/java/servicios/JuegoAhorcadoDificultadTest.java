package servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import dominio.ConfiguracionJuego;
import app.dtos.Dificultad;
import app.dtos.ServicioJuego;
import infraestructura.GeneradorAleatorioSemilla;
import infraestructura.RepositorioDiccionarioMemoria;
import infraestructura.RepositorioPuntuacionesCsv;
import java.util.List;
import java.util.ServiceLoader;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import app.casosuso.ConfigurarDificultadUC;
import app.casosuso.ConfigurarJuegoUC;
import app.casosuso.GestionarPuntuacionesUC;
import app.casosuso.IniciarPartidaUC;
import app.casosuso.ProcesarIntentoLetraUC;

/**
 * Pruebas unitarias TDD para la historia US-06 (CP-12 y CP-13):
 * seleccion y validacion de niveles de dificultad.
 */
class JuegoAhorcadoDificultadTest {

    @Test
    @DisplayName("CP-12: Al inicializar JuegoAhorcado la dificultad por defecto es MEDIA con 7 intentos")
    void dificultadPorDefectoEsMedia() {
        ServicioJuego servicio = new JuegoAhorcado();

        assertEquals(Dificultad.MEDIA, servicio.getDificultad());
        assertEquals(7, servicio.getDificultad().getIntentos());
    }

    @Test
    @DisplayName("CP-12: Seleccionar FACIL, MEDIA y DIFICIL configura 10, 7 y 5 intentos maximos")
    void seleccionarNivelesDeDificultad() {
        ServicioJuego servicio = new JuegoAhorcado();

        servicio.setDificultad(Dificultad.FACIL);
        assertEquals(Dificultad.FACIL, servicio.getDificultad());
        assertEquals(10, servicio.getDificultad().getIntentos());

        servicio.setDificultad(Dificultad.MEDIA);
        assertEquals(Dificultad.MEDIA, servicio.getDificultad());
        assertEquals(7, servicio.getDificultad().getIntentos());

        servicio.setDificultad(Dificultad.DIFICIL);
        assertEquals(Dificultad.DIFICIL, servicio.getDificultad());
        assertEquals(5, servicio.getDificultad().getIntentos());
    }

    @Test
    @DisplayName("CP-12: ConfigurarDificultadUC actualiza configuracion y reporta intentos por nivel")
    void orquestadorConfigurarDificultad() {
        ConfigurarDificultadUC casoUso = new ConfigurarDificultadUC();
        ConfiguracionJuego actual = ConfiguracionJuego.porDefecto();

        assertEquals(Dificultad.MEDIA, casoUso.obtenerActual(actual));
        assertEquals(7, casoUso.obtenerIntentosMaximos(actual));

        ConfiguracionJuego facil = casoUso.ejecutar(actual, Dificultad.FACIL);
        assertEquals(Dificultad.FACIL, casoUso.obtenerActual(facil));
        assertEquals(10, casoUso.obtenerIntentosMaximos(facil));

        ConfiguracionJuego dificil = casoUso.ejecutar(facil, Dificultad.DIFICIL);
        assertEquals(Dificultad.DIFICIL, casoUso.obtenerActual(dificil));
        assertEquals(5, casoUso.obtenerIntentosMaximos(dificil));
    }

    @Test
    @DisplayName("CP-13: setDificultad(null) lanza IllegalArgumentException y conserva la dificultad vigente")
    void setDificultadNulaConservaVigente() {
        ServicioJuego servicio = new JuegoAhorcado();

        assertThrows(IllegalArgumentException.class, () -> servicio.setDificultad(null));
        assertEquals(Dificultad.MEDIA, servicio.getDificultad());
        assertEquals(7, servicio.getDificultad().getIntentos());

        servicio.setDificultad(Dificultad.DIFICIL);
        assertThrows(IllegalArgumentException.class, () -> servicio.setDificultad(null));
        assertEquals(Dificultad.DIFICIL, servicio.getDificultad());
        assertEquals(5, servicio.getDificultad().getIntentos());
    }

    @Test
    @DisplayName("CP-13: ConfigurarDificultadUC y JuegoAhorcado rechazan argumentos nulos")
    void validacionesDePrecondicionesNulas() {
        ConfigurarDificultadUC casoUso = new ConfigurarDificultadUC();
        ConfiguracionJuego vigente = new ConfiguracionJuego(Dificultad.FACIL);

        assertThrows(IllegalArgumentException.class, () -> casoUso.ejecutar(vigente, null));
        assertEquals(Dificultad.FACIL, casoUso.obtenerActual(vigente));
        assertThrows(IllegalArgumentException.class, () -> casoUso.ejecutar(null, Dificultad.MEDIA));
        assertThrows(IllegalArgumentException.class, () -> casoUso.obtenerActual(null));
        assertThrows(IllegalArgumentException.class, () -> casoUso.obtenerIntentosMaximos(null));

        IniciarPartidaUC iniciar = new IniciarPartidaUC(new RepositorioDiccionarioMemoria());
        GestionarPuntuacionesUC puntuaciones = new GestionarPuntuacionesUC(new RepositorioPuntuacionesCsv());
        assertThrows(IllegalArgumentException.class, () -> new JuegoAhorcado(null, null));
        assertThrows(IllegalArgumentException.class, () -> new JuegoAhorcado.Dependencias(
                null,
                new ConfigurarJuegoUC(),
                iniciar,
                new ProcesarIntentoLetraUC(),
                puntuaciones,
                new GeneradorAleatorioSemilla()));
        assertThrows(IllegalArgumentException.class, () -> new JuegoAhorcado.Dependencias(
                new ConfigurarDificultadUC(),
                new ConfigurarJuegoUC(),
                iniciar,
                new ProcesarIntentoLetraUC(),
                puntuaciones,
                null));
    }

    @Test
    @DisplayName("SPI: ServiceLoader descubre JuegoAhorcado con dificultad inicial MEDIA")
    void descubrimientoSpiDeJuegoAhorcado() {
        List<ServicioJuego> proveedores = ServiceLoader.load(ServicioJuego.class)
                .stream()
                .map(ServiceLoader.Provider::get)
                .toList();

        assertEquals(1, proveedores.size());
        ServicioJuego servicio = proveedores.get(0);
        assertInstanceOf(JuegoAhorcado.class, servicio);
        assertEquals(Dificultad.MEDIA, servicio.getDificultad());
    }
}

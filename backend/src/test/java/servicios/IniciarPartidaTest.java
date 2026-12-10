package servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dominio.ConfiguracionJuego;
import dominio.EntradaDiccionario;
import dominio.EstadoPartida;
import dominio.PalabraOculta;
import app.dtos.Dificultad;
import app.dtos.EstadoJuego;
import app.dtos.ServicioJuego;
import app.dtos.VistaPartida;
import infraestructura.RepositorioDiccionarioMemoria;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.ServiceLoader;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import app.casosuso.IniciarPartidaUC;
import servicios.puertos.Repositorio;

/**
 * Pruebas unitarias TDD para la historia US-02 (CP-04, CP-05 y descubrimiento SPI):
 * inicio de partida con palabra oculta en guiones y reinicio limpio.
 */
class IniciarPartidaTest {

    @Test
    @DisplayName("CP-04: Iniciar partida con palabra JAVA muestra _ _ _ _, 0 aciertos y palabraSecreta vacia")
    void iniciarPartidaConPalabraJava() {
        Repositorio<EntradaDiccionario, String> repo = new RepositorioDiccionarioMemoria(
                List.of(new EntradaDiccionario(Dificultad.MEDIA, "JAVA")));
        ServicioJuego servicio = JuegoAhorcado.conDiccionario(repo);

        VistaPartida vista = servicio.nuevaPartida();

        assertEquals("_ _ _ _", vista.progreso());
        assertEquals(0, vista.aciertos());
        assertEquals(0, vista.fallos());
        assertEquals(7, vista.intentosRestantes());
        assertEquals(7, vista.intentosMaximos());
        assertTrue(vista.letrasUsadas().isEmpty());
        assertTrue(vista.letrasFalladas().isEmpty());
        assertEquals(EstadoJuego.EN_CURSO, vista.estado());
        assertEquals(Dificultad.MEDIA, vista.dificultad());
        assertEquals("", vista.palabraSecreta());
        assertEquals(0, vista.puntaje());
        assertEquals(vista, servicio.vistaActual());
    }

    @Test
    @DisplayName("CP-04 y US-06: Iniciar partida aplica los intentos maximos de FACIL (10) y DIFICIL (5)")
    void iniciarPartidaRespetaDificultadActiva() {
        Repositorio<EntradaDiccionario, String> repo = new RepositorioDiccionarioMemoria(List.of(
                new EntradaDiccionario(Dificultad.FACIL, "SOL"),
                new EntradaDiccionario(Dificultad.DIFICIL, "ALGORITMO")));
        ServicioJuego servicio = JuegoAhorcado.conDiccionario(repo);

        servicio.setDificultad(Dificultad.FACIL);
        VistaPartida vistaFacil = servicio.nuevaPartida();
        assertEquals("_ _ _", vistaFacil.progreso());
        assertEquals(10, vistaFacil.intentosRestantes());
        assertEquals(10, vistaFacil.intentosMaximos());
        assertEquals(Dificultad.FACIL, vistaFacil.dificultad());

        servicio.setDificultad(Dificultad.DIFICIL);
        VistaPartida vistaDificil = servicio.nuevaPartida();
        assertEquals("_ _ _ _ _ _ _ _ _", vistaDificil.progreso());
        assertEquals(5, vistaDificil.intentosRestantes());
        assertEquals(5, vistaDificil.intentosMaximos());
        assertEquals(Dificultad.DIFICIL, vistaDificil.dificultad());
    }

    @Test
    @DisplayName("CP-05: Iniciar segunda partida tras haber jugado reinicia mascara, fallos y letras usadas")
    void reinicioLimpioEnSegundaPartida() {
        Repositorio<EntradaDiccionario, String> repo = new RepositorioDiccionarioMemoria(
                List.of(new EntradaDiccionario(Dificultad.MEDIA, "CASA")));
        EstadoPartida partidaPreviaJugada = new EstadoPartida(
                new PalabraOculta("SOL"),
                Dificultad.MEDIA,
                2,
                List.of('S', 'X', 'Z', 'Q', 'W', 'K'),
                List.of('X', 'Z', 'Q', 'W', 'K'),
                EstadoJuego.PERDIDA,
                0);
        ServicioJuego servicio = JuegoAhorcado.conEstadoInicial(new IniciarPartidaUC(repo), partidaPreviaJugada);

        assertEquals(5, servicio.vistaActual().fallos());
        assertFalse(servicio.vistaActual().letrasUsadas().isEmpty());

        VistaPartida nueva = servicio.nuevaPartida();

        assertEquals("_ _ _ _", nueva.progreso());
        assertEquals(0, nueva.aciertos());
        assertEquals(0, nueva.fallos());
        assertEquals(7, nueva.intentosRestantes());
        assertEquals(7, nueva.intentosMaximos());
        assertTrue(nueva.letrasUsadas().isEmpty());
        assertTrue(nueva.letrasFalladas().isEmpty());
        assertEquals(EstadoJuego.EN_CURSO, nueva.estado());
        assertEquals("", nueva.palabraSecreta());
        assertEquals(0, nueva.puntaje());
    }

    @Test
    @DisplayName("CP-05: Si la frase contiene espacios, se preservan visibles sin ocultarse con guiones")
    void fraseConEspaciosPreservaEspaciosVisibles() {
        Repositorio<EntradaDiccionario, String> repo = new RepositorioDiccionarioMemoria(
                List.of(new EntradaDiccionario(Dificultad.MEDIA, "HOLA MUNDO")));
        ServicioJuego servicio = JuegoAhorcado.conDiccionario(repo);

        VistaPartida vista = servicio.nuevaPartida();

        assertEquals("_ _ _ _   _ _ _ _ _", vista.progreso());
        assertEquals(0, vista.aciertos());
        assertEquals("", vista.palabraSecreta());
        assertEquals(EstadoJuego.EN_CURSO, vista.estado());
    }

    @Test
    @DisplayName("SPI: ServiceLoader descubre JuegoAhorcado y permite iniciar partida sin dependencias externas")
    void descubrimientoSpiEInicioDePartida() {
        List<ServicioJuego> proveedores = ServiceLoader.load(ServicioJuego.class)
                .stream()
                .map(ServiceLoader.Provider::get)
                .toList();

        assertEquals(1, proveedores.size());
        ServicioJuego servicio = proveedores.get(0);
        assertInstanceOf(JuegoAhorcado.class, servicio);

        VistaPartida vista = servicio.nuevaPartida();
        assertEquals(EstadoJuego.EN_CURSO, vista.estado());
        assertEquals(Dificultad.MEDIA, vista.dificultad());
        assertEquals(7, vista.intentosRestantes());
        assertEquals(7, vista.intentosMaximos());
        assertEquals(0, vista.aciertos());
        assertEquals("", vista.palabraSecreta());
        assertTrue(vista.progreso().contains("_"));
    }

    @Test
    @DisplayName("Validaciones: vistaActual sin partida y diccionario vacio o con fallo lanzan excepciones")
    void validacionesDeCicloDeVidaYRepositorio() {
        ServicioJuego sinPartida = new JuegoAhorcado();
        assertThrows(IllegalStateException.class, sinPartida::vistaActual);

        Repositorio<EntradaDiccionario, String> soloFacil = new RepositorioDiccionarioMemoria(
                List.of(new EntradaDiccionario(Dificultad.FACIL, "SOL")));
        ServicioJuego servicioSinMedia = JuegoAhorcado.conDiccionario(soloFacil);
        assertThrows(IllegalStateException.class, servicioSinMedia::nuevaPartida);

        assertThrows(IllegalArgumentException.class, () -> new IniciarPartidaUC(null));
        IniciarPartidaUC uc = new IniciarPartidaUC(soloFacil);
        assertThrows(IllegalArgumentException.class, () -> uc.ejecutar(null));
        assertThrows(IllegalArgumentException.class, () -> JuegoAhorcado.conDiccionario(null));

        Repositorio<EntradaDiccionario, String> repoConError = new Repositorio<>() {
            @Override
            public EntradaDiccionario guardar(EntradaDiccionario entidad) throws IOException {
                throw new IOException("error simulado");
            }

            @Override
            public Optional<EntradaDiccionario> buscarPorId(String id) throws IOException {
                throw new IOException("error simulado");
            }

            @Override
            public List<EntradaDiccionario> listarTodos() throws IOException {
                throw new IOException("fallo lectura");
            }

            @Override
            public EntradaDiccionario actualizar(String id, EntradaDiccionario entidad) throws IOException {
                throw new IOException("error simulado");
            }

            @Override
            public boolean eliminarPorId(String id) throws IOException {
                throw new IOException("error simulado");
            }
        };
        IniciarPartidaUC ucConFallo = new IniciarPartidaUC(repoConError);
        assertThrows(IllegalStateException.class,
                () -> ucConFallo.ejecutar(ConfiguracionJuego.porDefecto()));
    }
}

package servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dominio.ConfiguracionJuego;
import dominio.EntradaDiccionario;
import dominio.EstadoPartida;
import app.dtos.Dificultad;
import app.dtos.EstadoJuego;
import app.dtos.ServicioJuego;
import app.dtos.VistaPartida;
import infraestructura.GeneradorAleatorioSemilla;
import infraestructura.RepositorioDiccionarioArchivo;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import app.casosuso.IniciarPartidaUC;
import servicios.puertos.GeneradorAleatorio;
import servicios.puertos.Repositorio;

/**
 * Pruebas unitarias TDD para la historia US-07 (CP-17 y CP-18):
 * filtrado estricto por dificultad activa, seleccion aleatoria preparada para semillas
 * e integracion del repositorio de archivo en IniciarPartidaUC y JuegoAhorcado.
 */
class DiccionarioSeleccionPalabraTest {

    private static final List<String> LETRAS_DE_DERROTA = List.of(
            "Z", "Q", "W", "X", "K", "Y", "J", "H", "B", "F");

    @Test
    @DisplayName("CP-17: IniciarPartidaUC filtra estrictamente por FACIL, MEDIA y DIFICIL")
    void filtradoEstrictoPorDificultadEnOrquestador(@TempDir Path tempDir) throws IOException {
        Files.writeString(tempDir.resolve("palabras.txt"), String.join("\n",
                "# Diccionario de prueba CP-17",
                "FACIL;CASA",
                "FACIL;GATO",
                "MEDIA;PLANETA",
                "MEDIA;TECLADO",
                "DIFICIL;ALGORITMO",
                "DIFICIL;ARQUITECTURA"), StandardCharsets.UTF_8);

        IniciarPartidaUC iniciarUC = new IniciarPartidaUC(new RepositorioDiccionarioArchivo(tempDir));
        GeneradorAleatorio generador = new GeneradorAleatorioSemilla();
        Set<String> faciles = Set.of("CASA", "GATO");
        Set<String> medias = Set.of("PLANETA", "TECLADO");
        Set<String> dificiles = Set.of("ALGORITMO", "ARQUITECTURA");

        for (int i = 0; i < 25; i++) {
            EntradaDiccionario facil = iniciarUC.seleccionarPalabra(Dificultad.FACIL, generador);
            assertEquals(Dificultad.FACIL, facil.dificultad());
            assertTrue(faciles.contains(facil.palabra()));

            EntradaDiccionario media = iniciarUC.seleccionarPalabra(Dificultad.MEDIA, generador);
            assertEquals(Dificultad.MEDIA, media.dificultad());
            assertTrue(medias.contains(media.palabra()));

            EntradaDiccionario dificil = iniciarUC.seleccionarPalabra(Dificultad.DIFICIL, generador);
            assertEquals(Dificultad.DIFICIL, dificil.dificultad());
            assertTrue(dificiles.contains(dificil.palabra()));
        }
    }

    @Test
    @DisplayName("CP-17: JuegoAhorcado elige unicamente palabras de la dificultad activa desde palabras.txt")
    void juegoAhorcadoFiltraPorDificultadActiva(@TempDir Path tempDir) throws IOException {
        Files.writeString(tempDir.resolve("palabras.txt"), String.join("\n",
                "FACIL;CASA",
                "FACIL;LUNA",
                "MEDIA;CAMINO",
                "MEDIA;PLANETA",
                "DIFICIL;ALGORITMO",
                "DIFICIL;COMPILADOR"), StandardCharsets.UTF_8);

        ServicioJuego servicio = JuegoAhorcado.conDiccionario(new RepositorioDiccionarioArchivo(tempDir));

        assertTrue(Set.of("CASA", "LUNA").contains(jugarYRevelarPalabra(servicio, Dificultad.FACIL)));
        assertTrue(Set.of("CAMINO", "PLANETA").contains(jugarYRevelarPalabra(servicio, Dificultad.MEDIA)));
        assertTrue(Set.of("ALGORITMO", "COMPILADOR").contains(jugarYRevelarPalabra(servicio, Dificultad.DIFICIL)));
    }

    @Test
    @DisplayName("CP-18: JuegoAhorcado recurre a resources/palabras.txt si el directorio externo esta vacio")
    void juegoAhorcadoConRespaldoDeResourcesIniciaPartidaEnCadaDificultad(@TempDir Path tempDirVacio)
            throws IOException {
        RepositorioDiccionarioArchivo repo = new RepositorioDiccionarioArchivo(tempDirVacio);
        Set<String> palabrasFacil = repo.listarTodos().stream()
                .filter(e -> e.dificultad() == Dificultad.FACIL)
                .map(EntradaDiccionario::palabra)
                .collect(Collectors.toSet());
        Set<String> palabrasDificil = repo.listarTodos().stream()
                .filter(e -> e.dificultad() == Dificultad.DIFICIL)
                .map(EntradaDiccionario::palabra)
                .collect(Collectors.toSet());

        IniciarPartidaUC iniciarUC = new IniciarPartidaUC(repo);
        GeneradorAleatorio generador = new GeneradorAleatorioSemilla();
        ServicioJuego servicio = JuegoAhorcado.conDiccionario(repo);

        servicio.setDificultad(Dificultad.FACIL);
        VistaPartida vistaFacil = servicio.nuevaPartida();
        assertEquals(EstadoJuego.EN_CURSO, vistaFacil.estado());
        assertEquals(10, vistaFacil.intentosMaximos());
        assertEquals("", vistaFacil.palabraSecreta());
        assertTrue(palabrasFacil.contains(iniciarUC.seleccionarPalabra(Dificultad.FACIL, generador).palabra()));

        servicio.setDificultad(Dificultad.DIFICIL);
        VistaPartida vistaDificil = servicio.nuevaPartida();
        assertEquals(EstadoJuego.EN_CURSO, vistaDificil.estado());
        assertEquals(5, vistaDificil.intentosMaximos());
        assertEquals("", vistaDificil.palabraSecreta());
        assertTrue(palabrasDificil.contains(iniciarUC.seleccionarPalabra(Dificultad.DIFICIL, generador).palabra()));
    }

    @Test
    @DisplayName("Preparacion US-11: IniciarPartidaUC acepta configuracion con semilla y Random determinista")
    void preparacionDeRandomConSemillaParaReproducibilidad(@TempDir Path tempDir) throws IOException {
        Files.writeString(tempDir.resolve("palabras.txt"), String.join("\n",
                "MEDIA;UNO",
                "MEDIA;DOS",
                "MEDIA;TRES",
                "MEDIA;CUATRO",
                "MEDIA;CINCO"), StandardCharsets.UTF_8);

        RepositorioDiccionarioArchivo repo = new RepositorioDiccionarioArchivo(tempDir);
        IniciarPartidaUC iniciarUC = new IniciarPartidaUC(repo);

        ConfiguracionJuego conSemilla42 = ConfiguracionJuego.porDefecto().conSemilla(42L);
        assertEquals(
                iniciarUC.ejecutar(conSemilla42).palabraOculta().textoOriginal(),
                iniciarUC.ejecutar(conSemilla42).palabraOculta().textoOriginal());

        EstadoPartida primera = iniciarUC.ejecutar(ConfiguracionJuego.porDefecto(), new Random(99L));
        EstadoPartida segunda = iniciarUC.ejecutar(ConfiguracionJuego.porDefecto(), new Random(99L));
        assertEquals(primera.palabraOculta().textoOriginal(), segunda.palabraOculta().textoOriginal());
    }

    @Test
    @DisplayName("Validaciones: argumentos nulos, dificultad sin palabras y fallo IO lanzan excepciones")
    void validacionesDeOrquestadorYErroresDeLectura(@TempDir Path tempDir) throws IOException {
        Files.writeString(tempDir.resolve("palabras.txt"), "FACIL;CASA\n", StandardCharsets.UTF_8);
        RepositorioDiccionarioArchivo repo = new RepositorioDiccionarioArchivo(tempDir);
        IniciarPartidaUC uc = new IniciarPartidaUC(repo);
        GeneradorAleatorio generador = new GeneradorAleatorioSemilla();

        assertThrows(IllegalArgumentException.class, () -> new IniciarPartidaUC(null));
        assertThrows(IllegalArgumentException.class, () -> JuegoAhorcado.conDiccionario(null));
        assertThrows(IllegalArgumentException.class, () -> uc.ejecutar(null, new Random(1L)));
        assertThrows(IllegalArgumentException.class,
                () -> uc.ejecutar(ConfiguracionJuego.porDefecto(), (Random) null));
        assertThrows(IllegalArgumentException.class, () -> uc.listarPorDificultad(null));
        assertThrows(IllegalArgumentException.class, () -> uc.seleccionarPalabra(null, generador));
        assertThrows(IllegalArgumentException.class, () -> uc.seleccionarPalabra(Dificultad.FACIL, null));
        assertThrows(IllegalStateException.class, () -> uc.seleccionarPalabra(Dificultad.DIFICIL, generador));

        Repositorio<EntradaDiccionario, String> repoConError = new Repositorio<>() {
            @Override
            public EntradaDiccionario guardar(EntradaDiccionario entidad) throws IOException {
                throw new IOException("error");
            }

            @Override
            public Optional<EntradaDiccionario> buscarPorId(String id) throws IOException {
                throw new IOException("error");
            }

            @Override
            public List<EntradaDiccionario> listarTodos() throws IOException {
                throw new IOException("fallo lectura");
            }

            @Override
            public EntradaDiccionario actualizar(String id, EntradaDiccionario entidad) throws IOException {
                throw new IOException("error");
            }

            @Override
            public boolean eliminarPorId(String id) throws IOException {
                throw new IOException("error");
            }
        };
        IniciarPartidaUC ucError = new IniciarPartidaUC(repoConError);
        assertThrows(IllegalStateException.class, () -> ucError.seleccionarPalabra(Dificultad.MEDIA, generador));
    }

    private String jugarYRevelarPalabra(ServicioJuego servicio, Dificultad dificultad) {
        servicio.setDificultad(dificultad);
        VistaPartida inicio = servicio.nuevaPartida();
        assertEquals(dificultad, inicio.dificultad());
        assertEquals(dificultad.getIntentos(), inicio.intentosMaximos());
        assertEquals("", inicio.palabraSecreta());

        for (String letra : LETRAS_DE_DERROTA) {
            if (servicio.vistaActual().terminada()) {
                break;
            }
            servicio.intentarLetra(letra);
        }
        VistaPartida fin = servicio.vistaActual();
        assertEquals(EstadoJuego.PERDIDA, fin.estado());
        return fin.palabraSecreta();
    }
}

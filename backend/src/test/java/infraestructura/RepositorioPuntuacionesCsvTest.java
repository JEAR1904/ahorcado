package infraestructura;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import app.dtos.Dificultad;
import app.dtos.Puntuacion;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Pruebas unitarias TDD para la infraestructura CSV de la historia US-09 (CP-21 a CP-23):
 * persistencia UTF-8 en puntuaciones.csv, sanitizacion de comas y saltos de linea,
 * manejo sin archivo previo y operaciones CRUD sobre Repositorio.
 */
class RepositorioPuntuacionesCsvTest {

    @Test
    @DisplayName("CP-21: Guardar crea puntuaciones.csv con encabezado, codificacion UTF-8 y sanitiza comas y saltos")
    void guardarCreaArchivoConEncabezadoYSanitizaNombre(@TempDir Path tempDir) throws IOException {
        RepositorioPuntuacionesCsv repositorio = new RepositorioPuntuacionesCsv(tempDir);
        Puntuacion primera = new Puntuacion("César", "JAVA", Dificultad.MEDIA, 5, 870);
        Puntuacion conComa = new Puntuacion("Jugador, Uno", "JAVA", Dificultad.MEDIA, 5, 870);
        Puntuacion conSalto = new Puntuacion("Ana\nBeto", "SOL", Dificultad.FACIL, 8, 860);

        Puntuacion guardada1 = repositorio.guardar(primera);
        Puntuacion guardada2 = repositorio.guardar(conComa);
        Puntuacion guardada3 = repositorio.guardar(conSalto);

        assertEquals("César", guardada1.nombre());
        assertEquals("Jugador  Uno", guardada2.nombre());
        assertEquals("Ana Beto", guardada3.nombre());

        Path archivo = tempDir.resolve(RepositorioPuntuacionesCsv.NOMBRE_ARCHIVO);
        assertTrue(Files.exists(archivo));
        List<String> lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
        assertEquals(List.of(
                RepositorioPuntuacionesCsv.ENCABEZADO_CSV,
                "César,JAVA,MEDIA,5,870",
                "Jugador  Uno,JAVA,MEDIA,5,870",
                "Ana Beto,SOL,FACIL,8,860"), lineas);
        assertEquals(List.of(guardada1, guardada2, guardada3), repositorio.listarTodos());
    }

    @Test
    @DisplayName("CP-23: Consultar listarTodos cuando no existe puntuaciones.csv devuelve lista vacia sin error")
    void listarSinArchivoPrevioRetornaListaVaciaSinCrearArchivo(@TempDir Path tempDirVacio) throws IOException {
        DirectorioDatosResolver resolvedor = new DirectorioDatosResolver(
                clave -> DirectorioDatosResolver.VARIABLE_ENTORNO.equals(clave)
                        ? tempDirVacio.toString()
                        : null);
        RepositorioPuntuacionesCsv repositorio = new RepositorioPuntuacionesCsv(resolvedor);

        List<Puntuacion> registros = repositorio.listarTodos();

        assertTrue(registros.isEmpty());
        assertFalse(Files.exists(tempDirVacio.resolve(RepositorioPuntuacionesCsv.NOMBRE_ARCHIVO)));
        assertThrows(UnsupportedOperationException.class,
                () -> registros.add(new Puntuacion("A", "SOL", Dificultad.FACIL, 8, 860)));
    }

    @Test
    @DisplayName("Lectura CSV tolera BOM UTF-8, lineas vacias/invalidas y anexa bien sin salto final previo")
    void lecturaToleranteYAnexadoSinSaltoFinalPrevio(@TempDir Path tempDir) throws IOException {
        Path archivo = tempDir.resolve(RepositorioPuntuacionesCsv.NOMBRE_ARCHIVO);
        String contenidoSinSaltoFinal = String.join("\n",
                "\uFEFF" + RepositorioPuntuacionesCsv.ENCABEZADO_CSV,
                "",
                "   ",
                "César,JAVA,MEDIA,5,870",
                "LINEA_MALFORMADA",
                "Ana,SOL,DESCONOCIDA,5,500",
                "Beto,SOL,FACIL,-1,500",
                "Luis,SOL,FACIL,5,NO_NUMERO",
                ",SOL,FACIL,5,500",
                "María,ARBOL,DIFICIL,3,800");
        Files.writeString(archivo, contenidoSinSaltoFinal, StandardCharsets.UTF_8);

        RepositorioPuntuacionesCsv repositorio = new RepositorioPuntuacionesCsv(tempDir);
        List<Puntuacion> iniciales = repositorio.listarTodos();
        assertEquals(List.of(
                new Puntuacion("César", "JAVA", Dificultad.MEDIA, 5, 870),
                new Puntuacion("María", "ARBOL", Dificultad.DIFICIL, 3, 800)), iniciales);

        Puntuacion nueva = new Puntuacion("Sofía", "LUNA", Dificultad.FACIL, 9, 980);
        repositorio.guardar(nueva);

        List<Puntuacion> finales = repositorio.listarTodos();
        assertEquals(3, finales.size());
        assertEquals(nueva, finales.get(2));
    }

    @Test
    @DisplayName("Operaciones CRUD sobre puntuaciones.csv y creacion de subdirectorio inexistente")
    void operacionesCrudCompletasSobreArchivoCsv(@TempDir Path tempDir) throws IOException {
        Path subdirectorio = tempDir.resolve("datos-ranking");
        RepositorioPuntuacionesCsv repositorio = new RepositorioPuntuacionesCsv(subdirectorio);
        Puntuacion p1 = new Puntuacion("César", "JAVA", Dificultad.MEDIA, 5, 870);
        Puntuacion p2 = new Puntuacion("Elena", "SOL", Dificultad.FACIL, 9, 960);
        Puntuacion p1Actualizada = new Puntuacion("César, Jr", "JAVA", Dificultad.DIFICIL, 4, 960);

        assertFalse(repositorio.eliminarPorId(0));
        assertEquals(Optional.empty(), repositorio.buscarPorId(0));
        assertThrows(IllegalArgumentException.class, () -> repositorio.actualizar(0, p1Actualizada));

        repositorio.guardar(p1);
        repositorio.guardar(p2);
        assertEquals(Optional.of(p1), repositorio.buscarPorId(0));
        assertEquals(Optional.of(p2), repositorio.buscarPorId(1));
        assertEquals(Optional.empty(), repositorio.buscarPorId(2));

        Puntuacion actualizada = repositorio.actualizar(0, p1Actualizada);
        assertEquals("César  Jr", actualizada.nombre());
        assertEquals(Optional.of(actualizada), repositorio.buscarPorId(0));
        assertThrows(IllegalArgumentException.class, () -> repositorio.actualizar(5, p2));

        assertTrue(repositorio.eliminarPorId(0));
        assertFalse(repositorio.eliminarPorId(5));
        assertEquals(List.of(p2), repositorio.listarTodos());
    }

    @Test
    @DisplayName("Validaciones de argumentos nulos/invalidos y propagacion de IOException real")
    void validacionesYPropagacionDeIoException(@TempDir Path tempDir) throws IOException {
        assertThrows(IllegalArgumentException.class, () -> new RepositorioPuntuacionesCsv((Path) null));
        assertThrows(IllegalArgumentException.class,
                () -> new RepositorioPuntuacionesCsv((DirectorioDatosResolver) null));

        RepositorioPuntuacionesCsv repo = new RepositorioPuntuacionesCsv(tempDir);
        Puntuacion valida = new Puntuacion("Ana", "SOL", Dificultad.FACIL, 8, 860);

        assertThrows(IllegalArgumentException.class, () -> repo.guardar(null));
        assertThrows(IllegalArgumentException.class,
                () -> repo.guardar(new Puntuacion(",,,", "SOL", Dificultad.FACIL, 8, 860)));
        assertThrows(IllegalArgumentException.class, () -> repo.buscarPorId(null));
        assertThrows(IllegalArgumentException.class, () -> repo.buscarPorId(-1));
        assertThrows(IllegalArgumentException.class, () -> repo.actualizar(null, valida));
        assertThrows(IllegalArgumentException.class, () -> repo.actualizar(-1, valida));
        assertThrows(IllegalArgumentException.class, () -> repo.actualizar(0, null));
        assertThrows(IllegalArgumentException.class, () -> repo.eliminarPorId(null));
        assertThrows(IllegalArgumentException.class, () -> repo.eliminarPorId(-1));

        Path archivoComoDirectorio = tempDir.resolve(RepositorioPuntuacionesCsv.NOMBRE_ARCHIVO);
        Files.createDirectories(archivoComoDirectorio);
        assertThrows(IOException.class, repo::listarTodos);
    }
}

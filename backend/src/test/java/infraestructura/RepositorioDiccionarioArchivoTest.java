package infraestructura;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dominio.EntradaDiccionario;
import app.dtos.Dificultad;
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
 * Pruebas unitarias TDD para la historia US-07 (CP-16 y CP-18):
 * lectura limpia de palabras.txt externo, resolucion de AHORCADO_DATA_DIR
 * y respaldo automatico a classpath:palabras.txt.
 */
class RepositorioDiccionarioArchivoTest {

    @Test
    @DisplayName("CP-16: Carga limpia de palabras.txt externo ignorando vacias, comentarios y espacios extra")
    void cargaLimpiaDeDiccionarioExterno(@TempDir Path tempDir) throws IOException {
        String contenido = String.join("\n",
                "\uFEFF# Encabezado de comentario",
                "   # Comentario con espacios previos",
                "",
                "   ",
                "FACIL;CASA",
                "  facil ;  árbol  ",
                "MEDIA;  VENTANA ",
                "DIFICIL;ALGORITMO",
                "LINEA_SIN_SEPARADOR",
                "DESCONOCIDA;PALABRA",
                "FACIL;   ",
                "MEDIA;UNO;DOS",
                "dificil;computadora");
        Files.writeString(tempDir.resolve("palabras.txt"), contenido, StandardCharsets.UTF_8);

        RepositorioDiccionarioArchivo repositorio = new RepositorioDiccionarioArchivo(tempDir);
        List<EntradaDiccionario> entradas = repositorio.listarTodos();

        assertEquals(List.of(
                new EntradaDiccionario(Dificultad.FACIL, "CASA"),
                new EntradaDiccionario(Dificultad.FACIL, "ÁRBOL"),
                new EntradaDiccionario(Dificultad.MEDIA, "VENTANA"),
                new EntradaDiccionario(Dificultad.DIFICIL, "ALGORITMO"),
                new EntradaDiccionario(Dificultad.DIFICIL, "COMPUTADORA")), entradas);
        assertThrows(UnsupportedOperationException.class,
                () -> entradas.add(new EntradaDiccionario(Dificultad.FACIL, "EXTRA")));
    }

    @Test
    @DisplayName("CP-18: Cuando falta palabras.txt en AHORCADO_DATA_DIR recurre a resources/palabras.txt")
    void respaldoAutomaticoAResourcesCuandoFaltaArchivoExterno(@TempDir Path tempDirVacio) throws IOException {
        DirectorioDatosResolver resolvedor = new DirectorioDatosResolver(
                clave -> DirectorioDatosResolver.VARIABLE_ENTORNO.equals(clave)
                        ? tempDirVacio.toString()
                        : null);
        RepositorioDiccionarioArchivo repositorio = new RepositorioDiccionarioArchivo(resolvedor);

        List<EntradaDiccionario> entradas = repositorio.listarTodos();

        assertFalse(entradas.isEmpty());
        assertTrue(entradas.contains(new EntradaDiccionario(Dificultad.FACIL, "CASA")));
        assertTrue(entradas.contains(new EntradaDiccionario(Dificultad.MEDIA, "VENTANA")));
        assertTrue(entradas.contains(new EntradaDiccionario(Dificultad.DIFICIL, "ARQUITECTURA")));
        assertTrue(entradas.stream().anyMatch(e -> e.dificultad() == Dificultad.FACIL));
        assertTrue(entradas.stream().anyMatch(e -> e.dificultad() == Dificultad.MEDIA));
        assertTrue(entradas.stream().anyMatch(e -> e.dificultad() == Dificultad.DIFICIL));
    }

    @Test
    @DisplayName("CP-16 y CP-18: Archivo externo en AHORCADO_DATA_DIR tiene prioridad sobre resources")
    void archivoExternoTienePrioridadSobreResources(@TempDir Path tempDir) throws IOException {
        Files.writeString(
                tempDir.resolve("palabras.txt"),
                "FACIL;SOL\nMEDIA;NUBE\nDIFICIL;QUARK\n",
                StandardCharsets.UTF_8);
        DirectorioDatosResolver resolvedor = new DirectorioDatosResolver(
                clave -> DirectorioDatosResolver.VARIABLE_ENTORNO.equals(clave) ? tempDir.toString() : null);

        RepositorioDiccionarioArchivo repositorio = new RepositorioDiccionarioArchivo(resolvedor);
        List<EntradaDiccionario> entradas = repositorio.listarTodos();

        assertEquals(3, entradas.size());
        assertEquals(List.of(
                new EntradaDiccionario(Dificultad.FACIL, "SOL"),
                new EntradaDiccionario(Dificultad.MEDIA, "NUBE"),
                new EntradaDiccionario(Dificultad.DIFICIL, "QUARK")), entradas);
    }

    @Test
    @DisplayName("DirectorioDatosResolver resuelve AHORCADO_DATA_DIR o utiliza data/ por defecto")
    void resolvedorDeDirectorioDeDatos(@TempDir Path tempDir) {
        DirectorioDatosResolver conVariable = new DirectorioDatosResolver(
                clave -> "  " + tempDir.toString() + "  ");
        assertEquals(tempDir, conVariable.resolverDirectorio());
        assertEquals(tempDir.resolve("palabras.txt"), conVariable.resolverArchivo("palabras.txt"));

        DirectorioDatosResolver sinVariable = new DirectorioDatosResolver(clave -> null);
        assertEquals(Path.of("data"), sinVariable.resolverDirectorio());
        assertEquals(Path.of("data", "palabras.txt"), sinVariable.resolverArchivo("palabras.txt"));

        DirectorioDatosResolver variableEnBlanco = new DirectorioDatosResolver(clave -> "   ");
        assertEquals(Path.of("data"), variableEnBlanco.resolverDirectorio());

        assertThrows(IllegalArgumentException.class, () -> new DirectorioDatosResolver(null));
        assertThrows(IllegalArgumentException.class, () -> DirectorioDatosResolver.conDirectorioFijo(null));
        assertThrows(IllegalArgumentException.class, () -> sinVariable.resolverArchivo(null));
        assertThrows(IllegalArgumentException.class, () -> sinVariable.resolverArchivo("  "));
    }

    @Test
    @DisplayName("Operaciones CRUD sobre palabras.txt externo y validaciones de argumentos")
    void operacionesCrudYValidaciones(@TempDir Path tempDir) throws IOException {
        Path subdirectorio = tempDir.resolve("datos-custom");
        RepositorioDiccionarioArchivo repo = new RepositorioDiccionarioArchivo(subdirectorio);
        EntradaDiccionario sol = new EntradaDiccionario(Dificultad.FACIL, "SOL");
        EntradaDiccionario solMedia = new EntradaDiccionario(Dificultad.MEDIA, "SOL");

        assertFalse(repo.eliminarPorId("SOL"));
        assertThrows(IllegalArgumentException.class, () -> repo.actualizar("SOL", solMedia));

        assertEquals(sol, repo.guardar(sol));
        assertTrue(Files.exists(subdirectorio.resolve("palabras.txt")));
        assertEquals(Optional.of(sol), repo.buscarPorId("sol"));
        assertEquals(List.of(sol), repo.listarTodos());

        assertEquals(solMedia, repo.actualizar("SOL", solMedia));
        assertEquals(Optional.of(solMedia), repo.buscarPorId("SOL"));
        assertThrows(IllegalArgumentException.class, () -> repo.actualizar("NOEXISTE", sol));

        assertTrue(repo.eliminarPorId("sol"));
        assertFalse(repo.eliminarPorId("sol"));
        assertEquals(List.of(), repo.listarTodos());
    }

    @Test
    @DisplayName("Validaciones de constructores y fallo controlado si falta recurso de respaldo")
    void validacionesDeConstructoresYFalloDeRespaldo(@TempDir Path tempDirVacio) {
        assertThrows(IllegalArgumentException.class, () -> new RepositorioDiccionarioArchivo((Path) null));
        assertThrows(IllegalArgumentException.class,
                () -> new RepositorioDiccionarioArchivo((DirectorioDatosResolver) null));
        assertThrows(IllegalArgumentException.class,
                () -> new RepositorioDiccionarioArchivo(
                        DirectorioDatosResolver.conDirectorioFijo(tempDirVacio), null));
        assertThrows(IllegalArgumentException.class,
                () -> new RepositorioDiccionarioArchivo(
                        DirectorioDatosResolver.conDirectorioFijo(tempDirVacio), "  "));

        RepositorioDiccionarioArchivo repo = new RepositorioDiccionarioArchivo(tempDirVacio);
        assertThrows(IllegalArgumentException.class, () -> repo.guardar(null));
        assertThrows(IllegalArgumentException.class, () -> repo.buscarPorId(null));
        assertThrows(IllegalArgumentException.class, () -> repo.buscarPorId(" "));
        assertThrows(IllegalArgumentException.class, () -> repo.actualizar(null,
                new EntradaDiccionario(Dificultad.FACIL, "SOL")));
        assertThrows(IllegalArgumentException.class, () -> repo.actualizar("SOL", null));
        assertThrows(IllegalArgumentException.class, () -> repo.eliminarPorId(null));
        assertThrows(IllegalArgumentException.class, () -> repo.eliminarPorId(""));

        RepositorioDiccionarioArchivo sinRespaldo = new RepositorioDiccionarioArchivo(
                DirectorioDatosResolver.conDirectorioFijo(tempDirVacio),
                "recurso-inexistente.txt");
        assertThrows(IOException.class, sinRespaldo::listarTodos);
    }
}

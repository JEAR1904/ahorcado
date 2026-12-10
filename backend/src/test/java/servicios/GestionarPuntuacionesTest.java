package servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dominio.EntradaDiccionario;
import app.dtos.Dificultad;
import app.dtos.EstadoJuego;
import app.dtos.Puntuacion;
import app.dtos.ServicioJuego;
import app.dtos.VistaPartida;
import infraestructura.RepositorioDiccionarioMemoria;
import infraestructura.RepositorioPuntuacionesCsv;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import app.casosuso.GestionarPuntuacionesUC;
import app.casosuso.IniciarPartidaUC;
import servicios.puertos.Repositorio;

/**
 * Pruebas unitarias TDD para la historia US-09 (CP-21, CP-22 y CP-23):
 * calculo de puntaje en backend, persistencia en puntuaciones.csv y ranking Top 10.
 */
class GestionarPuntuacionesTest {

    private ServicioJuego crearServicioConPalabraYDirectorio(
            Dificultad dificultad,
            String palabra,
            Path directorioDatos) {
        Repositorio<EntradaDiccionario, String> repoDiccionario = new RepositorioDiccionarioMemoria(
                List.of(new EntradaDiccionario(dificultad, palabra)));
        IniciarPartidaUC iniciarUC = new IniciarPartidaUC(repoDiccionario);
        GestionarPuntuacionesUC puntuacionesUC = new GestionarPuntuacionesUC(
                new RepositorioPuntuacionesCsv(directorioDatos));
        ServicioJuego servicio = JuegoAhorcado.conDependencias(iniciarUC, puntuacionesUC);
        servicio.setDificultad(dificultad);
        return servicio;
    }

    @Test
    @DisplayName("CP-21: Ganar partida en MEDIA calcula 870 puntos, crea CSV con encabezado y persiste fila de César")
    void guardarPuntuacionEnMediaCalculaPuntajeYPersisteCsv(@TempDir Path tempDir) throws IOException {
        ServicioJuego servicio = crearServicioConPalabraYDirectorio(Dificultad.MEDIA, "JAVA", tempDir);
        servicio.nuevaPartida();

        // MEDIA tiene 7 intentos; 2 fallos => 5 intentos restantes, palabra de 4 letras, mult 1.5 => 870
        servicio.intentarLetra("Z");
        servicio.intentarLetra("X");
        servicio.intentarLetra("J");
        servicio.intentarLetra("A");
        servicio.intentarLetra("V");

        VistaPartida vista = servicio.vistaActual();
        assertEquals(EstadoJuego.GANADA, vista.estado());
        assertEquals(5, vista.intentosRestantes());
        assertEquals(870, vista.puntaje());

        Puntuacion guardada = servicio.guardarPuntuacion("César");

        assertEquals(new Puntuacion("César", "JAVA", Dificultad.MEDIA, 5, 870), guardada);
        Path archivoCsv = tempDir.resolve(RepositorioPuntuacionesCsv.NOMBRE_ARCHIVO);
        assertTrue(Files.exists(archivoCsv));
        List<String> lineas = Files.readAllLines(archivoCsv, StandardCharsets.UTF_8);
        assertEquals(List.of(
                "nombre,palabra,dificultad,intentosRestantes,puntos",
                "César,JAVA,MEDIA,5,870"), lineas);
    }

    @Test
    @DisplayName("CP-21: Formula de puntaje aplica FACIL (1.0), DIFICIL (2.0) y sanitiza comas y saltos en el nombre")
    void formulaPorDificultadYSanitizacionDeNombreEnCsv(@TempDir Path tempDir) throws IOException {
        // FACIL: 10 intentos, 2 fallos -> 8 restantes, palabra SOL (3 letras), mult 1.0 => 860
        ServicioJuego facil = crearServicioConPalabraYDirectorio(Dificultad.FACIL, "SOL", tempDir);
        facil.nuevaPartida();
        facil.intentarLetra("A");
        facil.intentarLetra("B");
        facil.intentarLetra("S");
        facil.intentarLetra("O");
        facil.intentarLetra("L");
        Puntuacion registroFacil = facil.guardarPuntuacion("Jugador, Uno");
        assertEquals(new Puntuacion("Jugador  Uno", "SOL", Dificultad.FACIL, 8, 860), registroFacil);

        // DIFICIL: 5 intentos, 4 fallos -> 1 restante, palabra SOL (3 letras), mult 2.0 => 320
        ServicioJuego dificil = crearServicioConPalabraYDirectorio(Dificultad.DIFICIL, "SOL", tempDir);
        dificil.nuevaPartida();
        dificil.intentarLetra("A");
        dificil.intentarLetra("B");
        dificil.intentarLetra("C");
        dificil.intentarLetra("D");
        dificil.intentarLetra("S");
        dificil.intentarLetra("O");
        dificil.intentarLetra("L");
        Puntuacion registroDificil = dificil.guardarPuntuacion("César\r\nMeza");
        assertEquals(new Puntuacion("César Meza", "SOL", Dificultad.DIFICIL, 1, 320), registroDificil);

        List<String> lineas = Files.readAllLines(
                tempDir.resolve(RepositorioPuntuacionesCsv.NOMBRE_ARCHIVO), StandardCharsets.UTF_8);
        assertEquals(List.of(
                "nombre,palabra,dificultad,intentosRestantes,puntos",
                "Jugador  Uno,SOL,FACIL,8,860",
                "César Meza,SOL,DIFICIL,1,320"), lineas);
    }

    @Test
    @DisplayName("CP-22: Con 12 registros en puntuaciones.csv devuelve exactamente Top 10 ordenados descendentemente")
    void obtenerTop10ConDoceRegistrosOrdenaDescendenteYDesempataPorIntentos(@TempDir Path tempDir)
            throws IOException {
        Path archivoCsv = tempDir.resolve(RepositorioPuntuacionesCsv.NOMBRE_ARCHIVO);
        String contenido = String.join("\n",
                "nombre,palabra,dificultad,intentosRestantes,puntos",
                "P01,CASA,FACIL,2,280",
                "P02,SOL,MEDIA,7,1140",
                "P03,JAVA,MEDIA,4,720",
                "P04,ARBOL,DIFICIL,5,1200",
                "P05,LUNA,FACIL,1,180",
                "P06,MESA,MEDIA,6,1020",
                "P07,TECLADO,MEDIA,4,900",
                "P08,VENTANA,MEDIA,6,900",
                "P09,NUBE,FACIL,5,580",
                "P10,GATO,DIFICIL,3,760",
                "P11,PERRO,DIFICIL,4,1000",
                "P12,PLANETA,FACIL,8,940");
        Files.writeString(archivoCsv, contenido, StandardCharsets.UTF_8);

        GestionarPuntuacionesUC puntuacionesUC = new GestionarPuntuacionesUC(
                new RepositorioPuntuacionesCsv(tempDir));
        ServicioJuego servicio = JuegoAhorcado.conPuntuaciones(puntuacionesUC);

        List<Puntuacion> top10 = servicio.obtenerTop10();

        assertEquals(10, top10.size());
        assertEquals(List.of(
                new Puntuacion("P04", "ARBOL", Dificultad.DIFICIL, 5, 1200),
                new Puntuacion("P02", "SOL", Dificultad.MEDIA, 7, 1140),
                new Puntuacion("P06", "MESA", Dificultad.MEDIA, 6, 1020),
                new Puntuacion("P11", "PERRO", Dificultad.DIFICIL, 4, 1000),
                new Puntuacion("P12", "PLANETA", Dificultad.FACIL, 8, 940),
                new Puntuacion("P08", "VENTANA", Dificultad.MEDIA, 6, 900),
                new Puntuacion("P07", "TECLADO", Dificultad.MEDIA, 4, 900),
                new Puntuacion("P10", "GATO", Dificultad.DIFICIL, 3, 760),
                new Puntuacion("P03", "JAVA", Dificultad.MEDIA, 4, 720),
                new Puntuacion("P09", "NUBE", Dificultad.FACIL, 5, 580)), top10);
        assertThrows(UnsupportedOperationException.class,
                () -> top10.add(new Puntuacion("Extra", "SOL", Dificultad.FACIL, 1, 100)));
    }

    @Test
    @DisplayName("CP-23: Consultar Top 10 cuando no existe puntuaciones.csv devuelve lista vacia sin excepciones")
    void obtenerTop10SinArchivoPrevioDevuelveListaVacia(@TempDir Path tempDirVacio) throws IOException {
        GestionarPuntuacionesUC puntuacionesUC = new GestionarPuntuacionesUC(
                new RepositorioPuntuacionesCsv(tempDirVacio));
        ServicioJuego servicio = JuegoAhorcado.conPuntuaciones(puntuacionesUC);

        List<Puntuacion> top10 = servicio.obtenerTop10();

        assertEquals(List.of(), top10);
    }

    @Test
    @DisplayName("Validaciones US-09: rechaza guardar sin partida ganada, nombres invalidos o dependencias nulas")
    void validacionesDeCicloDeVidaYPrecondiciones(@TempDir Path tempDir) {
        ServicioJuego servicio = crearServicioConPalabraYDirectorio(Dificultad.DIFICIL, "SOL", tempDir);

        // Sin partida iniciada -> IllegalStateException
        assertThrows(IllegalStateException.class, () -> servicio.guardarPuntuacion("César"));

        // Partida EN_CURSO -> IllegalStateException
        servicio.nuevaPartida();
        assertThrows(IllegalStateException.class, () -> servicio.guardarPuntuacion("César"));

        // Partida PERDIDA -> IllegalStateException
        for (String fallo : List.of("A", "B", "C", "D", "E")) {
            servicio.intentarLetra(fallo);
        }
        assertEquals(EstadoJuego.PERDIDA, servicio.vistaActual().estado());
        assertThrows(IllegalStateException.class, () -> servicio.guardarPuntuacion("César"));

        // Partida GANADA con nombres invalidos -> IllegalArgumentException
        servicio.nuevaPartida();
        servicio.intentarLetra("S");
        servicio.intentarLetra("O");
        servicio.intentarLetra("L");
        assertEquals(EstadoJuego.GANADA, servicio.vistaActual().estado());
        assertThrows(IllegalArgumentException.class, () -> servicio.guardarPuntuacion(null));
        assertThrows(IllegalArgumentException.class, () -> servicio.guardarPuntuacion("   "));
        assertThrows(IllegalArgumentException.class, () -> servicio.guardarPuntuacion(" , \n "));

        // Dependencias nulas -> IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> new GestionarPuntuacionesUC(null));
        assertThrows(IllegalArgumentException.class, () -> JuegoAhorcado.conPuntuaciones(null));
        assertThrows(IllegalArgumentException.class, () -> JuegoAhorcado.conDependencias(null,
                new GestionarPuntuacionesUC(new RepositorioPuntuacionesCsv(tempDir))));
        assertThrows(IllegalArgumentException.class, () -> JuegoAhorcado.conDependencias(
                new IniciarPartidaUC(new RepositorioDiccionarioMemoria(
                        List.of(new EntradaDiccionario(Dificultad.FACIL, "SOL")))),
                null));
    }
}

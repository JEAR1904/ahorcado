package ahorcado.frontend;

import static ahorcado.frontend.ProcesoJuego.teclear;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ahorcado.frontend.app.bootstrap.App;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import resources.DibujoAhorcado;
import resources.MenuPrincipal;
import resources.OpcionMenu;
import resources.ServicioNoDisponible;
import views.PantallaPuntuaciones;

/**
 * Pruebas de integracion de extremo a extremo frontend - backend (docs/integration_tests.md).
 *
 * <p>Cada escenario arranca el juego real en otro proceso con {@link ProcesoJuego}: el frontend
 * descubre {@code servicios.JuegoAhorcado} por SPI, sin {@code FakeServicioJuego}, y el backend lee y
 * escribe archivos reales en una carpeta temporal indicada en {@code AHORCADO_DATA_DIR}.</p>
 */
class IntegracionFrontBackTest {

    private static final Pattern PALABRA_REVELADA =
            Pattern.compile("(?:Adivinaste la palabra|La palabra era) (\\p{Lu}+)");

    private Path datos;

    @BeforeEach
    void prepararCarpetaDeDatos() throws IOException {
        datos = Files.createTempDirectory("ahorcado-int");
    }

    private void escribirDiccionario(String... lineas) throws IOException {
        Files.write(datos.resolve("palabras.txt"), List.of(lineas), StandardCharsets.UTF_8);
    }

    private ProcesoJuego.Resultado jugar(String... lineas) throws IOException, InterruptedException {
        ProcesoJuego.Resultado resultado = ProcesoJuego.ejecutar(datos, teclear(lineas));
        assertEquals(0, resultado.codigoSalida(), resultado.salida());
        return resultado;
    }

    private static String alfabeto() {
        StringBuilder letras = new StringBuilder();
        for (char letra = 'A'; letra <= 'Z'; letra++) {
            letras.append(letra).append('\n');
        }
        return letras.toString();
    }

    private static List<String> palabrasEmbebidas(String dificultad) throws IOException {
        List<String> palabras = new ArrayList<>();
        try (InputStream recurso = IntegracionFrontBackTest.class.getResourceAsStream("/palabras.txt")) {
            assertNotNull(recurso, "No se encontro palabras.txt embebido en el backend");
            BufferedReader lector = new BufferedReader(new InputStreamReader(recurso, StandardCharsets.UTF_8));
            String linea = lector.readLine();
            while (linea != null) {
                String limpia = linea.trim();
                if (limpia.startsWith(dificultad + ";")) {
                    palabras.add(limpia.substring(dificultad.length() + 1).trim());
                }
                linea = lector.readLine();
            }
        }
        return palabras;
    }

    @Test
    @DisplayName("INT-01: App descubre servicios.JuegoAhorcado por SPI, muestra las 6 opciones y sale limpiamente")
    void int01DescubrimientoSpiYArranque() throws Exception {
        assertEquals("servicios.JuegoAhorcado", App.cargarServicio().getClass().getName());

        String salida = jugar("2", "2", "6").salida();

        for (OpcionMenu opcion : OpcionMenu.values()) {
            assertTrue(salida.contains(opcion.getNumero() + ") " + opcion.getTexto()), salida);
        }
        assertTrue(salida.contains("Dificultad actual: Media (7 intentos)"), salida);
        assertFalse(salida.contains(ServicioNoDisponible.MENSAJE), salida);
        assertTrue(salida.contains(MenuPrincipal.DESPEDIDA), salida);
    }

    @Test
    @DisplayName("INT-02: partida ganada con semilla 42, guardado en puntuaciones.csv y consulta del Top 10")
    void int02PartidaGanadaYTop10() throws Exception {
        escribirDiccionario("FACIL;CASA", "MEDIA;SOL", "DIFICIL;ALGORITMO");

        String salida = jugar("5", "2", "42", "3", "1", "S", "O", "L", "S", "César", "3", "6").salida();

        assertTrue(salida.contains("Semilla fijada en 42."), salida);
        assertTrue(salida.contains("¡GANASTE! Adivinaste la palabra SOL"), salida);
        assertTrue(salida.contains("Puntuación guardada."), salida);
        assertTrue(Pantallas.contar(salida, PantallaPuntuaciones.TITULO) >= 2, salida);
        assertTrue(salida.contains("César"), salida);
        Path csv = datos.resolve("puntuaciones.csv");
        assertTrue(Files.exists(csv), "El backend no creo puntuaciones.csv");
        String contenido = Files.readString(csv, StandardCharsets.UTF_8);
        assertTrue(contenido.contains("César") && contenido.contains("SOL"), contenido);
    }

    @Test
    @DisplayName("INT-03: derrota en Dificil con 5 fallos, dibujo ASCII progresivo y palabra revelada")
    void int03DerrotaConDibujoProgresivo() throws Exception {
        escribirDiccionario("FACIL;CASA", "MEDIA;SOL", "DIFICIL;ALGORITMO");

        String salida = jugar("2", "3", "1", "B", "C", "D", "E", "F", "6").salida();

        int anterior = -1;
        for (int fallos = 0; fallos <= 5; fallos++) {
            int posicion = salida.indexOf(DibujoAhorcado.dibujar(fallos, 5), anterior + 1);
            assertTrue(posicion > anterior, "Falta la etapa del dibujo con " + fallos + " fallos\n" + salida);
            anterior = posicion;
        }
        assertTrue(salida.contains("Intentos: 0 / 5"), salida);
        assertTrue(salida.contains("PERDISTE. Te quedaste sin intentos. La palabra era ALGORITMO."), salida);
        assertFalse(salida.contains("¿Guardar tu puntuación?"), salida);
    }

    @Test
    @DisplayName("INT-04: entradas invalidas y repetidas muestran aviso sin restar intentos")
    void int04EntradasInvalidasYRepetidas() throws Exception {
        escribirDiccionario("MEDIA;CASA");

        String salida = jugar("1", "7", "AB", "", "Z", "Z").salida();

        assertEquals(3, Pantallas.contar(salida, "Entrada no válida: escribe una sola letra (A-Z)."), salida);
        assertEquals(1, Pantallas.contar(salida, "La letra no está. Pierdes un intento."), salida);
        assertEquals(1, Pantallas.contar(salida, "Ya usaste esa letra. Prueba con otra."), salida);
        assertEquals(4, Pantallas.contar(salida, "Intentos: 7 / 7"), salida);
        assertEquals(2, Pantallas.contar(salida, "Intentos: 6 / 7"), salida);
        assertFalse(salida.contains("Intentos: 5 / 7"), salida);
    }

    @Test
    @DisplayName("INT-05: diccionario externo filtrado por dificultad (comentarios y lineas vacias ignorados)")
    void int05DiccionarioExterno() throws Exception {
        escribirDiccionario("# palabras de prueba", "", "FACIL;SOL", "   ", "DIFICIL;ALGORITMO");

        String salida = jugar("2", "1", "1", "S", "O", "L", "N", "6").salida();

        assertTrue(salida.contains("Nueva partida en dificultad Fácil. La palabra tiene 3 letras."), salida);
        assertTrue(salida.contains("¡GANASTE! Adivinaste la palabra SOL"), salida);
    }

    @Test
    @DisplayName("INT-05: sin palabras.txt externo se usa el diccionario embebido del backend")
    void int05RespaldoDiccionarioEmbebido() throws Exception {
        String salida = ProcesoJuego.ejecutar(datos, teclear("2", "1", "1") + alfabeto() + teclear("N", "6")).salida();

        assertTrue(salida.contains("Nueva partida en dificultad Fácil."), salida);
        Matcher revelada = PALABRA_REVELADA.matcher(salida);
        assertTrue(revelada.find(), "La partida no termino\n" + salida);
        assertTrue(palabrasEmbebidas("FACIL").contains(revelada.group(1)),
                "La palabra " + revelada.group(1) + " no es FACIL del diccionario embebido");
    }

    @Test
    @DisplayName("INT-06: con acentos activados desde Configuracion, 'a' revela la 'Á' de ÁRBOL")
    void int06AcentosActivadosYSemilla() throws Exception {
        escribirDiccionario("MEDIA;ÁRBOL");

        String salida = jugar("5", "1", "1", "2", "42", "3", "1", "a").salida();

        assertTrue(salida.contains("Normalizar acentos: DESACTIVADO."), salida);
        assertTrue(salida.contains("Normalizar acentos: ACTIVADO."), salida);
        assertTrue(salida.contains("Semilla fijada en 42."), salida);
        assertTrue(salida.contains("¡Bien! La letra está en la palabra."), salida);
        assertTrue(salida.contains("Palabra: Á _ _ _ _"), salida);
    }

    @Test
    @DisplayName("INT-06: con acentos desactivados desde Configuracion, 'a' cuenta como fallo en ÁRBOL")
    void int06AcentosDesactivados() throws Exception {
        escribirDiccionario("MEDIA;ÁRBOL");

        String salida = jugar("5", "1", "3", "1", "a").salida();

        assertTrue(salida.contains("La letra no está. Pierdes un intento."), salida);
        assertTrue(salida.contains("Intentos: 6 / 7"), salida);
        assertFalse(salida.contains("Palabra: Á _ _ _ _"), salida);
    }

    @Test
    @DisplayName("INT-07: AHORCADO_DATA_DIR como volumen: lee palabras.txt y conserva los records entre reinicios")
    void int07DirectorioDeDatosPersistente() throws Exception {
        escribirDiccionario("MEDIA;SOL");

        String primera = jugar("1", "S", "O", "L", "S", "Ernesto", "6").salida();
        String segunda = jugar("3", "6").salida();

        assertTrue(primera.contains("La palabra tiene 3 letras."), primera);
        assertTrue(Files.exists(datos.resolve("puntuaciones.csv")), "No se creo puntuaciones.csv en el volumen");
        assertTrue(segunda.contains(PantallaPuntuaciones.TITULO), segunda);
        assertTrue(segunda.contains("Ernesto") && segunda.contains("SOL"), segunda);
        assertFalse(segunda.contains(PantallaPuntuaciones.SIN_REGISTROS), segunda);
    }

    @Test
    @DisplayName("Criterio 4.1: frontend/src/main no importa dominio, servicios, app.casosuso ni infraestructura")
    void ceroAcoplamientoDirecto() throws IOException {
        Path codigoFront = Path.of(System.getProperty("basedir", ".")).resolve("src/main/java");
        assertTrue(Files.isDirectory(codigoFront), "No se encontro " + codigoFront.toAbsolutePath());
        List<String> prohibidos = new ArrayList<>();
        List<Path> fuentes;
        try (Stream<Path> archivos = Files.walk(codigoFront)) {
            fuentes = archivos.filter(p -> p.toString().endsWith(".java")).collect(Collectors.toList());
        }
        String patronProhibido = "\\s*import\\s+(static\\s+)?(dominio|servicios|infraestructura|app\\.casosuso)\\..*";
        for (Path archivo : fuentes) {
            for (String linea : Files.readAllLines(archivo, StandardCharsets.UTF_8)) {
                if (linea.matches(patronProhibido)) {
                    prohibidos.add(archivo.getFileName() + ": " + linea.trim());
                }
            }
        }
        assertTrue(prohibidos.isEmpty(), "Imports no permitidos: " + prohibidos);
    }
}

package servicios;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dominio.ConfiguracionJuego;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import app.casosuso.ConfigurarJuegoUC;
import app.casosuso.IniciarPartidaUC;
import servicios.puertos.GeneradorAleatorio;

/**
 * Pruebas unitarias TDD para la historia US-11 (CP-26 y CP-27):
 * configuracion de semilla determinista y modo aleatorio estandar para seleccion de palabras.
 */
class SemillaReproducibleTest {

    private static final List<String> ALFABETO_DE_RESOLUCION = List.of(
            "A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M",
            "N", "Ñ", "O", "P", "Q", "R", "S", "T", "U", "V", "W", "X", "Y", "Z");

    private static final Set<String> PALABRAS_MEDIA = Set.of(
            "PLANETA", "TECLADO", "VENTANA", "CAMINO", "GALLETA",
            "SOLARIS", "MONTAÑA", "CASCADA", "BRUJULA", "TORMENTA");

    private Path crearDiccionarioPrueba(Path tempDir) throws IOException {
        Path archivo = tempDir.resolve("palabras.txt");
        Files.writeString(archivo, String.join("\n",
                "# Diccionario de prueba US-11",
                "FACIL;CASA",
                "FACIL;GATO",
                "FACIL;LUNA",
                "FACIL;MESA",
                "FACIL;NUBE",
                "MEDIA;PLANETA",
                "MEDIA;TECLADO",
                "MEDIA;VENTANA",
                "MEDIA;CAMINO",
                "MEDIA;GALLETA",
                "MEDIA;SOLARIS",
                "MEDIA;MONTAÑA",
                "MEDIA;CASCADA",
                "MEDIA;BRUJULA",
                "MEDIA;TORMENTA",
                "DIFICIL;ALGORITMO",
                "DIFICIL;COMPILADOR",
                "DIFICIL;ARQUITECTURA",
                "DIFICIL;REPOSITORIO",
                "DIFICIL;ELECTRICIDAD"), StandardCharsets.UTF_8);
        return tempDir;
    }

    private ServicioJuego crearServicioConDiccionario(Path directorioDatos) {
        return JuegoAhorcado.conDiccionario(new RepositorioDiccionarioArchivo(directorioDatos));
    }

    private String iniciarYRevelarPalabra(ServicioJuego servicio) {
        VistaPartida inicio = servicio.nuevaPartida();
        assertEquals(EstadoJuego.EN_CURSO, inicio.estado());
        assertEquals("", inicio.palabraSecreta());

        for (String letra : ALFABETO_DE_RESOLUCION) {
            if (servicio.vistaActual().terminada()) {
                break;
            }
            servicio.intentarLetra(letra);
        }
        VistaPartida fin = servicio.vistaActual();
        assertTrue(fin.terminada());
        assertFalse(fin.palabraSecreta().isBlank());
        return fin.palabraSecreta();
    }

    private List<String> jugarSecuenciaDePalabras(ServicioJuego servicio, int cantidad) {
        List<String> palabras = new ArrayList<>();
        for (int i = 0; i < cantidad; i++) {
            palabras.add(iniciarYRevelarPalabra(servicio));
        }
        return List.copyOf(palabras);
    }

    @Test
    @DisplayName("Configuracion US-11: La semilla inicia vacia, se actualiza con Long y se limpia con null")
    void configuracionConsultaYLimpiezaDeSemilla() {
        ServicioJuego servicio = new JuegoAhorcado();

        assertEquals(Optional.empty(), servicio.getSemilla());

        servicio.setSemilla(42L);
        assertEquals(Optional.of(42L), servicio.getSemilla());

        servicio.setDificultad(Dificultad.DIFICIL);
        servicio.setNormalizarAcentos(false);
        assertEquals(Optional.of(42L), servicio.getSemilla());

        servicio.setSemilla(null);
        assertEquals(Optional.empty(), servicio.getSemilla());
    }

    @Test
    @DisplayName("CP-26: Dos instancias independientes con semilla 42L seleccionan la misma secuencia de palabras")
    void determinismoEntreDosInstanciasConSemillaIdentica(@TempDir Path tempDir) throws IOException {
        Path directorio = crearDiccionarioPrueba(tempDir);
        ServicioJuego sesionA = crearServicioConDiccionario(directorio);
        ServicioJuego sesionB = crearServicioConDiccionario(directorio);

        sesionA.setDificultad(Dificultad.MEDIA);
        sesionB.setDificultad(Dificultad.MEDIA);
        sesionA.setSemilla(42L);
        sesionB.setSemilla(42L);

        List<String> secuenciaA = jugarSecuenciaDePalabras(sesionA, 8);
        List<String> secuenciaB = jugarSecuenciaDePalabras(sesionB, 8);

        assertEquals(secuenciaA.get(0), secuenciaB.get(0));
        assertEquals(secuenciaA, secuenciaB);
        assertTrue(PALABRAS_MEDIA.containsAll(secuenciaA));
    }

    @Test
    @DisplayName("CP-26: Reconfigurar la semilla 42L en la misma instancia reinicia el generador determinista")
    void reconfigurarSemillaReiniciaGeneradorDeterminista(@TempDir Path tempDir) throws IOException {
        Path directorio = crearDiccionarioPrueba(tempDir);
        ServicioJuego servicio = crearServicioConDiccionario(directorio);
        servicio.setDificultad(Dificultad.MEDIA);

        servicio.setSemilla(42L);
        List<String> primeraCorrida = jugarSecuenciaDePalabras(servicio, 6);

        servicio.setSemilla(42L);
        List<String> segundaCorrida = jugarSecuenciaDePalabras(servicio, 6);

        assertEquals(primeraCorrida.get(0), segundaCorrida.get(0));
        assertEquals(primeraCorrida, segundaCorrida);
    }

    @Test
    @DisplayName("CP-27: Semilla null opera en modo aleatorio estandar sin lanzar NullPointerException")
    void semillaNulaOperaEnModoAleatorioEstandarSinErrores(@TempDir Path tempDir) throws IOException {
        Path directorio = crearDiccionarioPrueba(tempDir);
        ServicioJuego servicio = crearServicioConDiccionario(directorio);
        servicio.setDificultad(Dificultad.MEDIA);

        servicio.setSemilla(42L);
        assertDoesNotThrow(() -> servicio.setSemilla(null));
        assertEquals(Optional.empty(), servicio.getSemilla());

        List<String> seleccionadas = jugarSecuenciaDePalabras(servicio, 6);
        assertEquals(6, seleccionadas.size());
        assertTrue(PALABRAS_MEDIA.containsAll(seleccionadas));
    }

    @Test
    @DisplayName("CP-27: Dos semillas distintas (42L vs 99999L) producen secuencias independientes")
    void semillasDistintasGeneranSecuenciasIndependientes(@TempDir Path tempDir) throws IOException {
        Path directorio = crearDiccionarioPrueba(tempDir);
        ServicioJuego servicioSemilla42 = crearServicioConDiccionario(directorio);
        ServicioJuego servicioSemilla99999 = crearServicioConDiccionario(directorio);

        servicioSemilla42.setDificultad(Dificultad.MEDIA);
        servicioSemilla99999.setDificultad(Dificultad.MEDIA);
        servicioSemilla42.setSemilla(42L);
        servicioSemilla99999.setSemilla(99999L);

        List<String> secuencia42 = jugarSecuenciaDePalabras(servicioSemilla42, 10);
        List<String> secuencia99999 = jugarSecuenciaDePalabras(servicioSemilla99999, 10);

        assertTrue(PALABRAS_MEDIA.containsAll(secuencia42));
        assertTrue(PALABRAS_MEDIA.containsAll(secuencia99999));
        assertNotEquals(secuencia42, secuencia99999);
    }

    @Test
    @DisplayName("Dominio, adaptador y orquestadores US-11: validaciones y reinicio de GeneradorAleatorioSemilla")
    void validacionesAdaptadorDominioYOrquestadores(@TempDir Path tempDir) throws IOException {
        GeneradorAleatorioSemilla generadorA = new GeneradorAleatorioSemilla(42L);
        GeneradorAleatorioSemilla generadorB = new GeneradorAleatorioSemilla(42L);
        assertEquals(Optional.of(42L), generadorA.obtenerSemilla());
        assertEquals(generadorA.siguienteEntero(100), generadorB.siguienteEntero(100));
        assertThrows(IllegalArgumentException.class, () -> generadorA.siguienteEntero(0));
        assertThrows(IllegalArgumentException.class, () -> generadorA.siguienteEntero(-5));

        generadorA.configurarSemilla(null);
        assertEquals(Optional.empty(), generadorA.obtenerSemilla());
        int valorAleatorio = generadorA.siguienteEntero(10);
        assertTrue(valorAleatorio >= 0 && valorAleatorio < 10);

        ConfiguracionJuego conSemillaNula = new ConfiguracionJuego(Dificultad.FACIL, false, null);
        assertEquals(Optional.empty(), conSemillaNula.semilla());
        ConfiguracionJuego conSemilla = conSemillaNula.conSemilla(77L);
        assertEquals(Optional.of(77L), conSemilla.semilla());

        ConfigurarJuegoUC uc = new ConfigurarJuegoUC();
        assertEquals(Optional.of(77L), uc.obtenerSemilla(uc.configurarSemilla(conSemillaNula, 77L)));
        assertThrows(IllegalArgumentException.class, () -> uc.configurarSemilla(null, 42L));
        assertThrows(IllegalArgumentException.class, () -> uc.configurarSemilla(null, 42L, generadorA));
        assertThrows(IllegalArgumentException.class, () -> uc.configurarSemilla(conSemillaNula, 42L, null));
        assertThrows(IllegalArgumentException.class, () -> uc.obtenerSemilla(null));

        Path directorio = crearDiccionarioPrueba(tempDir);
        IniciarPartidaUC iniciarUC = new IniciarPartidaUC(new RepositorioDiccionarioArchivo(directorio));
        assertThrows(IllegalArgumentException.class,
                () -> iniciarUC.seleccionarPalabra(Dificultad.MEDIA, null));
        assertThrows(IllegalArgumentException.class,
                () -> iniciarUC.ejecutar(null, (GeneradorAleatorio) generadorA));
        assertThrows(IllegalArgumentException.class,
                () -> iniciarUC.ejecutar(ConfiguracionJuego.porDefecto(), (GeneradorAleatorio) null));
    }
}

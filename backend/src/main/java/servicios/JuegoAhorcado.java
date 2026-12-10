package servicios;

import app.casosuso.ConfigurarDificultadUC;
import app.casosuso.ConfigurarJuegoUC;
import app.casosuso.GestionarPuntuacionesUC;
import app.casosuso.IniciarPartidaUC;
import app.casosuso.ProcesarIntentoLetraUC;
import app.dtos.Dificultad;
import app.dtos.Puntuacion;
import app.dtos.ResultadoIntento;
import app.dtos.ServicioJuego;
import app.dtos.VistaPartida;
import dominio.ConfiguracionJuego;
import dominio.EntradaDiccionario;
import dominio.EstadoPartida;
import infraestructura.GeneradorAleatorioSemilla;
import infraestructura.RepositorioDiccionarioArchivo;
import infraestructura.RepositorioPuntuacionesCsv;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import servicios.puertos.GeneradorAleatorio;
import servicios.puertos.Repositorio;

/**
 * Fachada SPI de la capa de negocio ({@link ServicioJuego}) descubierta via {@link java.util.ServiceLoader}.
 *
 * <p>Delega cada historia de usuario a los cinco orquestadores de casos de uso dedicados en
 * {@code app.casosuso.*}, manteniendo separadas las reglas de dominio de la interfaz SPI.</p>
 */
public class JuegoAhorcado implements ServicioJuego {

    private final ConfigurarDificultadUC configurarDificultadUC;
    private final ConfigurarJuegoUC configurarJuegoUC;
    private final IniciarPartidaUC iniciarPartidaUC;
    private final ProcesarIntentoLetraUC procesarIntentoLetraUC;
    private final GestionarPuntuacionesUC gestionarPuntuacionesUC;
    private final GeneradorAleatorio generadorAleatorio;
    private ConfiguracionJuego configuracion;
    private EstadoPartida partidaActual;

    /**
     * Constructor publico sin parametros requerido por {@link java.util.ServiceLoader}.
     */
    public JuegoAhorcado() {
        this(Dependencias.porDefecto(), null);
    }

    JuegoAhorcado(Dependencias dependencias, EstadoPartida partidaInicial) {
        if (dependencias == null) {
            throw new IllegalArgumentException("dependencias no puede ser nulo");
        }
        this.configurarDificultadUC = dependencias.configurarDificultadUC();
        this.configurarJuegoUC = dependencias.configurarJuegoUC();
        this.iniciarPartidaUC = dependencias.iniciarPartidaUC();
        this.procesarIntentoLetraUC = dependencias.procesarIntentoLetraUC();
        this.gestionarPuntuacionesUC = dependencias.gestionarPuntuacionesUC();
        this.generadorAleatorio = dependencias.generadorAleatorio();
        this.configuracion = ConfiguracionJuego.porDefecto();
        this.partidaActual = partidaInicial;
    }

    static JuegoAhorcado conDiccionario(Repositorio<EntradaDiccionario, String> repositorioDiccionario) {
        return conDependencias(new IniciarPartidaUC(repositorioDiccionario), puntuacionesPorDefecto());
    }

    static JuegoAhorcado conPuntuaciones(GestionarPuntuacionesUC gestionarPuntuacionesUC) {
        return conDependencias(iniciarPartidaPorDefecto(), gestionarPuntuacionesUC);
    }

    static JuegoAhorcado conDependencias(
            IniciarPartidaUC iniciarPartidaUC,
            GestionarPuntuacionesUC gestionarPuntuacionesUC) {
        return new JuegoAhorcado(
                new Dependencias(
                        new ConfigurarDificultadUC(),
                        new ConfigurarJuegoUC(),
                        iniciarPartidaUC,
                        new ProcesarIntentoLetraUC(),
                        gestionarPuntuacionesUC,
                        new GeneradorAleatorioSemilla()),
                null);
    }

    static JuegoAhorcado conEstadoInicial(IniciarPartidaUC iniciarPartidaUC, EstadoPartida partidaInicial) {
        return new JuegoAhorcado(
                new Dependencias(
                        new ConfigurarDificultadUC(),
                        new ConfigurarJuegoUC(),
                        iniciarPartidaUC,
                        new ProcesarIntentoLetraUC(),
                        puntuacionesPorDefecto(),
                        new GeneradorAleatorioSemilla()),
                partidaInicial);
    }

    private static IniciarPartidaUC iniciarPartidaPorDefecto() {
        return new IniciarPartidaUC(new RepositorioDiccionarioArchivo());
    }

    private static GestionarPuntuacionesUC puntuacionesPorDefecto() {
        return new GestionarPuntuacionesUC(new RepositorioPuntuacionesCsv());
    }

    @Override
    public VistaPartida nuevaPartida() {
        partidaActual = iniciarPartidaUC.ejecutar(configuracion, generadorAleatorio);
        return partidaActual.aVistaPartida();
    }

    @Override
    public ResultadoIntento intentarLetra(String entrada) {
        boolean normalizar = configurarJuegoUC.estaNormalizacionAcentosActiva(configuracion);
        ProcesarIntentoLetraUC.ResultadoProcesamiento resultado =
                procesarIntentoLetraUC.ejecutar(partidaActual, entrada, normalizar);
        partidaActual = resultado.nuevoEstado();
        return resultado.resultado();
    }

    @Override
    public VistaPartida vistaActual() {
        if (partidaActual == null) {
            throw new IllegalStateException("No existe una partida iniciada");
        }
        return partidaActual.aVistaPartida();
    }

    @Override
    public Dificultad getDificultad() {
        return configurarDificultadUC.obtenerActual(configuracion);
    }

    @Override
    public void setDificultad(Dificultad dificultad) {
        configuracion = configurarDificultadUC.ejecutar(configuracion, dificultad);
    }

    @Override
    public boolean isNormalizarAcentos() {
        return configurarJuegoUC.estaNormalizacionAcentosActiva(configuracion);
    }

    @Override
    public void setNormalizarAcentos(boolean activar) {
        configuracion = configurarJuegoUC.configurarNormalizacionAcentos(configuracion, activar);
    }

    @Override
    public Optional<Long> getSemilla() {
        return configurarJuegoUC.obtenerSemilla(configuracion);
    }

    @Override
    public void setSemilla(Long semilla) {
        configuracion = configurarJuegoUC.configurarSemilla(configuracion, semilla, generadorAleatorio);
    }

    @Override
    public Puntuacion guardarPuntuacion(String nombre) throws IOException {
        return gestionarPuntuacionesUC.guardar(partidaActual, nombre);
    }

    @Override
    public List<Puntuacion> obtenerTop10() throws IOException {
        return gestionarPuntuacionesUC.obtenerTop10();
    }

    record Dependencias(
            ConfigurarDificultadUC configurarDificultadUC,
            ConfigurarJuegoUC configurarJuegoUC,
            IniciarPartidaUC iniciarPartidaUC,
            ProcesarIntentoLetraUC procesarIntentoLetraUC,
            GestionarPuntuacionesUC gestionarPuntuacionesUC,
            GeneradorAleatorio generadorAleatorio) {

        Dependencias {
            validarNoNulo(configurarDificultadUC, "configurarDificultadUC");
            validarNoNulo(configurarJuegoUC, "configurarJuegoUC");
            validarNoNulo(iniciarPartidaUC, "iniciarPartidaUC");
            validarNoNulo(procesarIntentoLetraUC, "procesarIntentoLetraUC");
            validarNoNulo(gestionarPuntuacionesUC, "gestionarPuntuacionesUC");
            validarNoNulo(generadorAleatorio, "generadorAleatorio");
        }

        static Dependencias porDefecto() {
            return new Dependencias(
                    new ConfigurarDificultadUC(),
                    new ConfigurarJuegoUC(),
                    iniciarPartidaPorDefecto(),
                    new ProcesarIntentoLetraUC(),
                    puntuacionesPorDefecto(),
                    new GeneradorAleatorioSemilla());
        }

        private static void validarNoNulo(Object valor, String nombre) {
            if (valor == null) {
                throw new IllegalArgumentException(nombre + " no puede ser nulo");
            }
        }
    }
}

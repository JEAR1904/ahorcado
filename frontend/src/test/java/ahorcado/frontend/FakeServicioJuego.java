package ahorcado.frontend;

import app.dtos.Dificultad;
import app.dtos.EstadoJuego;
import app.dtos.Puntuacion;
import app.dtos.ResultadoIntento;
import app.dtos.ServicioJuego;
import app.dtos.VistaPartida;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * Implementacion falsa del contrato para probar el front sin el backend.
 * Siempre juega con la palabra indicada (por defecto CASA).
 */
class FakeServicioJuego implements ServicioJuego {

    private final String palabra;
    private final List<Puntuacion> guardadas = new ArrayList<>();
    private Dificultad dificultad = Dificultad.MEDIA;
    private boolean normalizar = true;
    private Long semilla;
    private boolean fallarArchivo;
    private Set<Character> usadas;
    private int restantes;

    FakeServicioJuego() {
        this("CASA");
    }

    FakeServicioJuego(String palabra) {
        this.palabra = palabra;
    }

    /** Hace que guardar y leer puntuaciones lancen IOException. */
    void simularErrorDeArchivo() {
        fallarArchivo = true;
    }

    List<Puntuacion> getGuardadas() {
        return guardadas;
    }

    @Override
    public VistaPartida nuevaPartida() {
        usadas = new LinkedHashSet<>();
        restantes = dificultad.getIntentos();
        return vistaActual();
    }

    @Override
    public ResultadoIntento intentarLetra(String entrada) {
        if (vistaActual().terminada()) {
            return ResultadoIntento.PARTIDA_TERMINADA;
        }
        String limpia = entrada == null ? "" : entrada.trim().toUpperCase(Locale.ROOT);
        if (limpia.length() != 1 || !Character.isLetter(limpia.charAt(0))) {
            return ResultadoIntento.INVALIDA;
        }
        char letra = limpia.charAt(0);
        if (!usadas.add(letra)) {
            return ResultadoIntento.REPETIDA;
        }
        if (palabra.indexOf(letra) >= 0) {
            return ResultadoIntento.ACIERTO;
        }
        restantes--;
        return ResultadoIntento.FALLO;
    }

    @Override
    public VistaPartida vistaActual() {
        StringBuilder progreso = new StringBuilder();
        boolean completa = true;
        int aciertos = 0;
        for (char letra : palabra.toCharArray()) {
            if (progreso.length() > 0) {
                progreso.append(' ');
            }
            if (usadas.contains(letra)) {
                progreso.append(letra);
                aciertos++;
            } else {
                progreso.append('_');
                completa = false;
            }
        }
        EstadoJuego estado = completa ? EstadoJuego.GANADA
                : restantes == 0 ? EstadoJuego.PERDIDA : EstadoJuego.EN_CURSO;
        List<Character> falladas = new ArrayList<>();
        for (Character letra : usadas) {
            if (palabra.indexOf(letra) < 0) {
                falladas.add(letra);
            }
        }
        return new VistaPartida(progreso.toString(), restantes, dificultad.getIntentos(), aciertos,
                new ArrayList<>(usadas), falladas, estado, dificultad,
                estado == EstadoJuego.EN_CURSO ? "" : palabra, estado == EstadoJuego.GANADA ? 100 : 0);
    }

    @Override
    public Dificultad getDificultad() {
        return dificultad;
    }

    @Override
    public void setDificultad(Dificultad dificultad) {
        this.dificultad = dificultad;
    }

    @Override
    public boolean isNormalizarAcentos() {
        return normalizar;
    }

    @Override
    public void setNormalizarAcentos(boolean activar) {
        normalizar = activar;
    }

    @Override
    public Optional<Long> getSemilla() {
        return Optional.ofNullable(semilla);
    }

    @Override
    public void setSemilla(Long semilla) {
        this.semilla = semilla;
    }

    @Override
    public Puntuacion guardarPuntuacion(String nombre) throws IOException {
        if (fallarArchivo) {
            throw new IOException("disco lleno");
        }
        VistaPartida vista = vistaActual();
        if (vista.estado() != EstadoJuego.GANADA) {
            throw new IllegalStateException("Solo se guardan partidas ganadas");
        }
        Puntuacion registro = new Puntuacion(nombre, palabra, dificultad, vista.intentosRestantes(), vista.puntaje());
        guardadas.add(registro);
        return registro;
    }

    @Override
    public List<Puntuacion> obtenerTop10() throws IOException {
        if (fallarArchivo) {
            throw new IOException("archivo dañado");
        }
        return new ArrayList<>(guardadas);
    }
}

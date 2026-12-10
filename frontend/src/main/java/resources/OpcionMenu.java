package resources;

import java.util.Optional;

/**
 * Opciones del menu principal (US-01).
 */
public enum OpcionMenu {
    /** Iniciar una partida nueva. */
    NUEVA_PARTIDA("1", "Nueva partida"),
    /** Elegir la dificultad. */
    DIFICULTAD("2", "Dificultad"),
    /** Ver la tabla Top 10. */
    PUNTUACIONES("3", "Puntuaciones"),
    /** Ver reglas y ejemplo. */
    AYUDA("4", "Ayuda"),
    /** Normalizar acentos y semilla. */
    CONFIGURACION("5", "Configuración"),
    /** Terminar el programa. */
    SALIR("6", "Salir");

    private final String numero;
    private final String texto;

    OpcionMenu(String numero, String texto) {
        this.numero = numero;
        this.texto = texto;
    }

    public String getNumero() {
        return numero;
    }

    public String getTexto() {
        return texto;
    }

    /**
     * Convierte lo que escribio el jugador en una opcion del menu.
     *
     * @param entrada texto capturado en consola
     * @return la opcion elegida, o vacio si no es un numero del 1 al 6
     */
    public static Optional<OpcionMenu> desde(String entrada) {
        if (entrada == null) {
            return Optional.empty();
        }
        String limpia = entrada.trim();
        for (OpcionMenu opcion : values()) {
            if (opcion.numero.equals(limpia)) {
                return Optional.of(opcion);
            }
        }
        return Optional.empty();
    }
}

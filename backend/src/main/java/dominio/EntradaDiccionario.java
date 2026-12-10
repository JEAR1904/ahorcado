package dominio;

import app.dtos.Dificultad;
import java.util.Locale;

/**
 * Entrada inmutable del diccionario que asocia una palabra secreta con su nivel de dificultad.
 *
 * @param dificultad nivel de dificultad al que pertenece la palabra (no nulo)
 * @param palabra texto de la palabra o frase en mayusculas sin espacios extremos (no nulo ni vacio)
 */
public record EntradaDiccionario(Dificultad dificultad, String palabra) {

    /**
     * Valida y normaliza los campos de la entrada del diccionario.
     */
    public EntradaDiccionario {
        if (dificultad == null) {
            throw new IllegalArgumentException("La dificultad de la entrada no puede ser nula");
        }
        if (palabra == null || palabra.isBlank()) {
            throw new IllegalArgumentException("La palabra del diccionario no puede ser nula ni vacia");
        }
        palabra = palabra.trim().toUpperCase(Locale.ROOT);
    }
}

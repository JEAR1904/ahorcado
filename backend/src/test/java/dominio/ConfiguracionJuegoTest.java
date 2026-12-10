package dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import app.dtos.Dificultad;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias de dominio para {@link ConfiguracionJuego} (US-06: CP-12 y CP-13).
 */
class ConfiguracionJuegoTest {

    @Test
    @DisplayName("CP-12: La configuracion por defecto usa dificultad MEDIA con 7 intentos maximos")
    void configuracionPorDefectoUsaMedia() {
        ConfiguracionJuego configuracion = ConfiguracionJuego.porDefecto();

        assertEquals(Dificultad.MEDIA, configuracion.dificultad());
        assertEquals(7, configuracion.intentosMaximos());
    }

    @Test
    @DisplayName("CP-12: conDificultad asigna 10, 7 y 5 intentos sin mutar la configuracion previa")
    void conDificultadActualizaInmutablemente() {
        ConfiguracionJuego inicial = ConfiguracionJuego.porDefecto();

        ConfiguracionJuego facil = inicial.conDificultad(Dificultad.FACIL);
        ConfiguracionJuego media = facil.conDificultad(Dificultad.MEDIA);
        ConfiguracionJuego dificil = media.conDificultad(Dificultad.DIFICIL);

        assertEquals(Dificultad.MEDIA, inicial.dificultad());
        assertNotSame(inicial, facil);

        assertEquals(Dificultad.FACIL, facil.dificultad());
        assertEquals(10, facil.intentosMaximos());

        assertEquals(Dificultad.MEDIA, media.dificultad());
        assertEquals(7, media.intentosMaximos());

        assertEquals(Dificultad.DIFICIL, dificil.dificultad());
        assertEquals(5, dificil.intentosMaximos());
    }

    @Test
    @DisplayName("CP-13: Rechaza dificultad nula con IllegalArgumentException sin alterar la vigente")
    void rechazaDificultadNula() {
        assertThrows(IllegalArgumentException.class, () -> new ConfiguracionJuego(null));

        ConfiguracionJuego vigente = new ConfiguracionJuego(Dificultad.DIFICIL);
        assertThrows(IllegalArgumentException.class, () -> vigente.conDificultad(null));
        assertEquals(Dificultad.DIFICIL, vigente.dificultad());
        assertEquals(5, vigente.intentosMaximos());
    }
}

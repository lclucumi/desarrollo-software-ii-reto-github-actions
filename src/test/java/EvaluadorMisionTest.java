import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EvaluadorMisionTest {
    private final EvaluadorMision evaluador = new EvaluadorMision();

    // Entrada: cap 1000, cargas 400+600 = 1000. Esperado: true. Riesgo: error de frontera (< en vez de <=).
    @Test
    void aceptaCapacidadExacta() {
        Mision mision = new Mision("Aurora", 1000, List.of(400, 600));
        assertTrue(evaluador.puedeDespegar(mision));
    }

    // Entrada: cap 1000, cargas 400+601 = 1001. Esperado: false. Riesgo: aceptar sobrecarga.
    @Test
    void rechazaCargaSuperiorAlLimite() {
        Mision mision = new Mision("Aurora", 1000, List.of(400, 601));
        assertFalse(evaluador.puedeDespegar(mision));
    }

    // Entrada: cap 1000, cargas 400+500 = 900. Esperado: true. Riesgo: rechazar cargas válidas.
    @Test
    void aceptaCargaInferiorAlLimite() {
        Mision mision = new Mision("Aurora", 1000, List.of(400, 500));
        assertTrue(evaluador.puedeDespegar(mision));
    }

    // Entrada: cap 1000, carga -1. Esperado: IllegalArgumentException. Riesgo: pesos negativos que compensan sobrecarga.
    @Test
    void rechazaPesoNegativo() {
        Mision mision = new Mision("Aurora", 1000, List.of(500, -1));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> evaluador.puedeDespegar(mision));
        assertTrue(ex.getMessage().contains("negativos"));
    }

    // Entrada: cap 0. Esperado: IllegalArgumentException. Riesgo: aceptar naves sin capacidad.
    @Test
    void rechazaCapacidadCero() {
        Mision mision = new Mision("Aurora", 0, new ArrayList<Integer>());
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> evaluador.puedeDespegar(mision));
        assertTrue(ex.getMessage().contains("capacidad"));
    }

    // Entrada: cap -5. Esperado: IllegalArgumentException. Riesgo: capacidad negativa aceptada.
    @Test
    void rechazaCapacidadNegativa() {
        Mision mision = new Mision("Aurora", -5, List.of(1));
        assertThrows(IllegalArgumentException.class, () -> evaluador.puedeDespegar(mision));
    }

    // Entrada: cap 1000, lista vacía. Esperado: true (peso total 0). Riesgo: fallo con lista vacía.
    @Test
    void aceptaListaVaciaConCapacidadPositiva() {
        Mision mision = new Mision("Aurora", 1000, new ArrayList<Integer>());
        assertTrue(evaluador.puedeDespegar(mision));
    }

    // Entrada: cap MAX_VALUE, cargas MAX_VALUE+1 (suma int desbordaría a negativo). Esperado: false. Riesgo: overflow.
    @Test
    void sumaGrandeNoSeDesborda() {
        Mision mision = new Mision("Gigante", Integer.MAX_VALUE, List.of(Integer.MAX_VALUE, 1));
        assertFalse(evaluador.puedeDespegar(mision));
    }
}

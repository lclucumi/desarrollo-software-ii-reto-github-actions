import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EvaluadorMisionTest {
    private final EvaluadorMision evaluador = new EvaluadorMision();

    @Test
    void aceptaCargaConPesoExactoALaCapacidad() {
        var mision = new Mision("Aurora", 1000, List.of(400, 600));

        assertTrue(evaluador.puedeDespegar(mision));
    }

    @Test
    void aceptaCargaInferiorALaCapacidad() {
        var mision = new Mision("Aurora", 1000, List.of(300, 500));

        assertTrue(evaluador.puedeDespegar(mision));
    }

    @Test
    void rechazaCargaSuperiorALaCapacidad() {
        var mision = new Mision("Aurora", 1000, List.of(400, 601));

        assertFalse(evaluador.puedeDespegar(mision));
    }

    @Test
    void rechazaPesosNegativos() {
        var mision = new Mision("Aurora", 1000, List.of(-1));

        assertThrows(IllegalArgumentException.class, () -> evaluador.puedeDespegar(mision));
    }

    @Test
    void rechazaCapacidadCero() {
        var mision = new Mision("Aurora", 0, List.of(0));

        assertThrows(IllegalArgumentException.class, () -> evaluador.puedeDespegar(mision));
    }

    @Test
    void rechazaCapacidadNegativa() {
        var mision = new Mision("Aurora", -1, List.of());

        assertThrows(IllegalArgumentException.class, () -> evaluador.puedeDespegar(mision));
    }

    @Test
    void aceptaListaDeCargasVacia() {
        var mision = new Mision("Aurora", 1000, List.of());

        assertTrue(evaluador.puedeDespegar(mision));
    }

    @Test
    void rechazaSumaQueSuperaCapacidadSinDesbordarse() {
        var mision = new Mision("Aurora", Integer.MAX_VALUE,
            List.of(Integer.MAX_VALUE, Integer.MAX_VALUE));

        assertFalse(evaluador.puedeDespegar(mision));
    }
}

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EvaluadorMisionTest {
    private final EvaluadorMision evaluador = new EvaluadorMision();

    @Test
    void aceptaCargaExacta() {
        assertTrue(evaluador.puedeDespegar(new Mision("Aurora", 1000, List.of(400, 600))));
    }

    @Test
    void rechazaCargaSuperior() {
        assertFalse(evaluador.puedeDespegar(new Mision("Aurora", 1000, List.of(400, 601))));
    }

    @Test
    void aceptaCargaInferior() {
        assertTrue(evaluador.puedeDespegar(new Mision("Aurora", 1000, List.of(400, 599))));
    }

    @Test
    void rechazaPesoNegativo() {
        assertThrows(IllegalArgumentException.class,
            () -> evaluador.puedeDespegar(new Mision("Aurora", 1000, List.of(1001, -1))));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rechazaCapacidadInvalida(int capacidad) {
        assertThrows(IllegalArgumentException.class,
            () -> evaluador.puedeDespegar(new Mision("Aurora", capacidad, List.of())));
    }

    @Test
    void aceptaCargaVacia() {
        assertTrue(evaluador.puedeDespegar(new Mision("Aurora", 1000, List.of())));
    }

    @Test
    void rechazaCargaGrandeSinDesbordamiento() {
        assertFalse(evaluador.puedeDespegar(
            new Mision("Aurora", Integer.MAX_VALUE, List.of(Integer.MAX_VALUE, Integer.MAX_VALUE))));
    }
}

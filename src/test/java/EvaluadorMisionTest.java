import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EvaluadorMisionTest {
    private final EvaluadorMision evaluador = new EvaluadorMision();

    @Test
    @DisplayName("Entrada: capacidad 1000, cargas [400, 600] | Esperado: true | Riesgo: rechazo incorrecto del límite exacto")
    void aceptaCargaQueIgualaLaCapacidad() {
        assertTrue(evaluador.puedeDespegar(new Mision("Aurora", 1000, List.of(400, 600))));
    }

    @Test
    @DisplayName("Entrada: capacidad 1000, cargas [400, 601] | Esperado: false | Riesgo: aceptar una carga superior al límite")
    void rechazaCargaSuperiorALaCapacidad() {
        assertFalse(evaluador.puedeDespegar(new Mision("Aurora", 1000, List.of(400, 601))));
    }

    @Test
    @DisplayName("Entrada: capacidad 1000, cargas [400, 599] | Esperado: true | Riesgo: rechazo incorrecto de una carga inferior al límite")
    void aceptaCargaInferiorALaCapacidad() {
        assertTrue(evaluador.puedeDespegar(new Mision("Aurora", 1000, List.of(400, 599))));
    }

    @Test
    @DisplayName("Entrada: capacidad 0 y -1, cargas vacías | Esperado: IllegalArgumentException | Riesgo: permitir capacidad no positiva")
    void rechazaCapacidadNoPositiva() {
        assertThrows(IllegalArgumentException.class,
                () -> evaluador.puedeDespegar(new Mision("Aurora", 0, List.of())));
        assertThrows(IllegalArgumentException.class,
                () -> evaluador.puedeDespegar(new Mision("Aurora", -1, List.of())));
    }

    @Test
    @DisplayName("Entrada: capacidad 1000, cargas [100, -1] | Esperado: IllegalArgumentException | Riesgo: aceptar un peso negativo")
    void rechazaPesosNegativos() {
        assertThrows(IllegalArgumentException.class,
                () -> evaluador.puedeDespegar(new Mision("Aurora", 1000, List.of(100, -1))));
    }

    @Test
    @DisplayName("Entrada: capacidad 1, cargas [] | Esperado: true | Riesgo: rechazar carga vacía con peso total cero")
    void aceptaCargaVaciaConCapacidadPositiva() {
        assertTrue(evaluador.puedeDespegar(new Mision("Aurora", 1, List.of())));
    }

    @Test
    @DisplayName("Entrada: capacidad Integer.MAX_VALUE, cargas [Integer.MAX_VALUE, 1] | Esperado: false | Riesgo: desbordamiento de la suma")
    void sumaPesosGrandesSinDesbordarse() {
        assertFalse(evaluador.puedeDespegar(
                new Mision("Aurora", Integer.MAX_VALUE, List.of(Integer.MAX_VALUE, 1))));
    }
}

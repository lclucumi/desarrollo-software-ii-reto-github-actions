import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MisionTest {
    // Esta prueba verifica una propiedad del modelo, no la regla de capacidad.
    @Test void protegeLaListaDeCargas() {
        // Preparamos una lista modificable para observar si el modelo mantiene una copia.
        var cargas = new ArrayList<>(List.of(400, 600));
        var mision = new Mision("Aurora", 1000, cargas);
        // Modificamos la lista original después de construir la misión.
        cargas.add(50);
        // La lista de la misión debe conservar solo los dos valores iniciales.
        assertEquals(List.of(400, 600), mision.cargasKg());
    }

    @Test
    void aceptaCargaConCapacidadExacta() {
        var mision = new Mision("Aurora", 1000, List.of(400, 600));

        assertTrue(new EvaluadorMision().puedeDespegar(mision));
    }

    @Test
    void rechazaCargaSuperiorAlLimite() {
        var mision = new Mision("Aurora", 1000, List.of(400, 601));

        assertFalse(new EvaluadorMision().puedeDespegar(mision));
    }

    @Test
    void aceptaCargaInferiorAlLimite() {
        var mision = new Mision("Aurora", 1000, List.of(400, 599));

        assertTrue(new EvaluadorMision().puedeDespegar(mision));
    }

    @Test
    void rechazaPesoNegativo() {
        var mision = new Mision("Aurora", 1000, List.of(-1));

        var excepcion = assertThrows(
            IllegalArgumentException.class,
            () -> new EvaluadorMision().puedeDespegar(mision)
        );
        assertEquals("Los pesos de carga no pueden ser negativos.", excepcion.getMessage());
    }

    @Test
    void rechazaCapacidadNoValida() {
        var misionCero = new Mision("Aurora", 0, List.of());
        var misionNegativa = new Mision("Aurora", -1, List.of());

        assertThrows(
            IllegalArgumentException.class,
            () -> new EvaluadorMision().puedeDespegar(misionCero)
        );
        assertThrows(
            IllegalArgumentException.class,
            () -> new EvaluadorMision().puedeDespegar(misionNegativa)
        );
    }

    @Test
    void aceptaListaVaciaConCapacidadPositiva() {
        var mision = new Mision("Aurora", 1000, List.of());

        assertTrue(new EvaluadorMision().puedeDespegar(mision));
    }

    @Test
    void sumaPesosGrandesSinUsarEnterosDe32Bits() {
        var mision = new Mision(
            "Aurora",
            Integer.MAX_VALUE,
            List.of(Integer.MAX_VALUE, 1)
        );

        assertFalse(new EvaluadorMision().puedeDespegar(mision));
    }
}

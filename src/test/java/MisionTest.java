import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MisionTest {
    
    @Test
    void aceptaCapacidadExacta() {
        var evaluador = new EvaluadorMision();
        var mision = new Mision("Aurora", 1000, List.of(400, 600));
        assertTrue(evaluador.puedeDespegar(mision));
        System.out.println("Prueba de capacidad exacta pasada.");
    }
    
@Test
    void aceptaCargaInferiorAlLimite() {
        var evaluador = new EvaluadorMision();
        var mision = new Mision("Aurora", 1000, List.of(400, 500));

        assertTrue(evaluador.puedeDespegar(mision));
    }

    @Test
    void rechazaCargaSuperiorAlLimite() {
        var evaluador = new EvaluadorMision();
        var mision = new Mision("Aurora", 1000, List.of(400, 601));

        assertFalse(evaluador.puedeDespegar(mision));
    }

    @Test
    void aceptaListaDeCargasVacia() {
        var evaluador = new EvaluadorMision();
        var mision = new Mision("Aurora", 1000, List.of());

        assertTrue(evaluador.puedeDespegar(mision));
    }

    @Test
    void rechazaPesoNegativo() {
        var evaluador = new EvaluadorMision();
        var mision = new Mision("Aurora", 1000, List.of(400, -1));

        assertThrows(IllegalArgumentException.class, () -> evaluador.puedeDespegar(mision));
    }

    @Test
    void rechazaCapacidadCero() {
        var evaluador = new EvaluadorMision();
        var mision = new Mision("Aurora", 0, List.of(100));

        assertThrows(IllegalArgumentException.class, () -> evaluador.puedeDespegar(mision));
    }

    @Test
    void rechazaCapacidadNegativa() {
        var evaluador = new EvaluadorMision();
        var mision = new Mision("Aurora", -500, List.of(100));

        assertThrows(IllegalArgumentException.class, () -> evaluador.puedeDespegar(mision));
    }

    @Test
    void rechazaMisionNula() {
        var evaluador = new EvaluadorMision();

        assertThrows(IllegalArgumentException.class, () -> evaluador.puedeDespegar(null));
    }

    @Test
    void evitaDesbordamientoConPesosGrandes() {
        var evaluador = new EvaluadorMision();
        // Si se sumara usando int en lugar de long, dos Integer.MAX_VALUE darían -2 y aprobarían por error.
        var mision = new Mision("Aurora", 1000, List.of(Integer.MAX_VALUE, Integer.MAX_VALUE));

        assertFalse(evaluador.puedeDespegar(mision));
    }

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
    // RETO: agreguen pruebas del evaluador; estas aún no están cubiertas.
}

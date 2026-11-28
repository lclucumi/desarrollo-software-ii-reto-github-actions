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

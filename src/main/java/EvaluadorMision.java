/** Evalúa las reglas de carga de una misións. */
public class EvaluadorMision {
    /**
     * Devuelve true si el peso total de las cargas es menor o igual a la capacidad;
     * false si la supera. Lanza IllegalArgumentException si los datos son inválidos.
     * Una lista vacía se acepta cuando la capacidad es positiva.*/
    public boolean puedeDespegar(Mision mision) {
        if (mision == null) {
            throw new IllegalArgumentException("La misión no puede ser nula");
        }
        if (mision.capacidadKg() <= 0) {
            throw new IllegalArgumentException(
                "La capacidad debe ser mayor que cero (recibida: " + mision.capacidadKg() + " kg)");
        }
        // long evita el desbordamiento al sumar muchos enteros grandes.
        long total = 0;
        for (int peso : mision.cargasKg()) {
            if (peso < 0) {
                throw new IllegalArgumentException(
                    "Los pesos de carga no pueden ser negativos (recibido: " + peso + " kg)");
            }
            total += peso;
        }
        return total <= mision.capacidadKg();
    }
}
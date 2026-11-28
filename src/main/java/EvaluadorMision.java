/** Evalúa las reglas de carga de una misión. */
public class EvaluadorMision {
    // Recibe una misión y devuelve true si cabe en la capacidad o false si la supera.
    // Si los datos son inválidos, lanza IllegalArgumentException.
    public boolean puedeDespegar(Mision mision) {
        if (mision == null) {
            throw new IllegalArgumentException("La misión no puede ser nula.");
        }
        if (mision.capacidadKg() <= 0) {
            throw new IllegalArgumentException("La capacidad debe ser mayor que cero.");
        }

        // Usamos long para evitar desbordamiento al sumar varios pesos enteros grandes.
        long pesoTotal = 0L;
        for (int peso : mision.cargasKg()) {
            if (peso < 0) {
                throw new IllegalArgumentException("Los pesos de las cargas no pueden ser negativos.");
            }
            pesoTotal += peso;
        }

        return pesoTotal <= mision.capacidadKg();
    }
}
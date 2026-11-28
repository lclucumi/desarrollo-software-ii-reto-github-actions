/** Evalúa las reglas de carga de una misión. */
public class EvaluadorMision {
    public boolean puedeDespegar(Mision mision) {
        if (mision.capacidadKg() <= 0) {
            throw new IllegalArgumentException("La capacidad debe ser mayor que cero.");
        }

        long pesoTotal = 0;
        for (int peso : mision.cargasKg()) {
            if (peso < 0) {
                throw new IllegalArgumentException("Los pesos no pueden ser negativos.");
            }
            pesoTotal += peso;
        }
        return pesoTotal <= mision.capacidadKg();
    }
}

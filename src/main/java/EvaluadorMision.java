/** Evalúa las reglas de carga de una misión. */
public class EvaluadorMision {
    // Recibe una misión y devuelve si su carga cabe dentro de la capacidad.
    public boolean puedeDespegar(Mision mision) {
        if (mision == null) {
            throw new IllegalArgumentException("La misión no puede ser nula.");
        }
        if (mision.capacidadKg() <= 0) {
            throw new IllegalArgumentException("La capacidad debe ser mayor que cero.");
        }

        long pesoTotal = 0L;
        for (int cargaKg : mision.cargasKg()) {
            if (cargaKg < 0) {
                throw new IllegalArgumentException("Los pesos no pueden ser negativos.");
            }
            pesoTotal += cargaKg;
        }

        return pesoTotal <= mision.capacidadKg();
    }
}

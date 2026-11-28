/** Evalúa las reglas de carga de una misión. */
public class EvaluadorMision {
        // Recibe una misión y deberá devolver true si cabe o false si supera la capacidad.
        // Los datos inválidos deberán generar IllegalArgumentException: revisen el enunciado.

    public boolean puedeDespegar(Mision mision) {
        // RETO: validar capacidad y pesos, sumar cargas y comprobar el límite.
        // Esta excepción anuncia que la regla todavía no está implementada.
        // Reemplácenla al desarrollar la solución; no es un error de instalación.

        if (mision == null) {
            throw new IllegalArgumentException("La misión no puede ser nula.");
        }
        if (mision.capacidadKg() <= 0) {
            throw new IllegalArgumentException("La capacidad debe ser mayor que cero.");
        }

        long pesoTotal = 0;
        for (Integer pesoKg : mision.cargasKg()) {
            if (pesoKg == null) {
                throw new IllegalArgumentException("Los pesos de carga no pueden ser nulos.");
            }
            if (pesoKg < 0) {
                throw new IllegalArgumentException("Los pesos de carga no pueden ser negativos.");
            }
            pesoTotal += pesoKg.longValue();
        }

        return pesoTotal <= mision.capacidadKg();
    }
}

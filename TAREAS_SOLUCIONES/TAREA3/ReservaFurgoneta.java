package tarea3;

import java.time.LocalDate;

public class ReservaFurgoneta extends Reserva {

	private static final double IVA = 0.21;
    public static final double SUPLEMENTO_CARGA = 35.0;
    private double capacidadKg;

    public ReservaFurgoneta(String codigo, String cliente, double tarifaDiaria, int diasAlquiler, LocalDate fechaInicio, double capacidadKg) {
        super(codigo, cliente, tarifaDiaria, diasAlquiler, fechaInicio);
        this.capacidadKg = capacidadKg;
    }

    public ReservaFurgoneta(String codigo, String cliente, double tarifaDiaria, int diasAlquiler, double importeFinal,
                            LocalDate fechaInicio, LocalDate fechaDevolucionPrevista, LocalDate fechaDevolucionReal, double capacidadKg) {
        super(codigo, cliente, tarifaDiaria, diasAlquiler, importeFinal, fechaInicio, fechaDevolucionPrevista, fechaDevolucionReal);
        this.capacidadKg = capacidadKg;
    }

    @Override
    public void calcularImporteFinal() {
        double subtotal = (tarifaDiaria * diasAlquiler) + SUPLEMENTO_CARGA;
        this.importeFinal = subtotal + (subtotal * IVA);
    }

    @Override
    protected LocalDate calcularFechaDevolucionPrevista() {
        return fechaInicio.plusDays(diasAlquiler + 1); // +1 día de cortesía logística
    }

    @Override
    public String aFormatoFichero() {
        String fReal = (fechaDevolucionReal != null) ? fechaDevolucionReal.toString() : "NULL";
        return String.join(";", "FURGONETA", codigo, cliente, String.valueOf(tarifaDiaria),
                String.valueOf(diasAlquiler), String.valueOf(importeFinal),
                fechaInicio.toString(), fechaDevolucionPrevista.toString(), fReal, String.valueOf(capacidadKg));
    }

    @Override
    public String toString() {
        return "FURGONETA (" + capacidadKg + " kg) -> " + super.toString();
    }

}

package tarea3;

import java.time.LocalDate;

public class ReservaTurismo extends Reserva{

	private static final double IVA = 0.21;

    public ReservaTurismo(String codigo, String cliente, double tarifaDiaria, int diasAlquiler, LocalDate fechaInicio) {
        super(codigo, cliente, tarifaDiaria, diasAlquiler, fechaInicio);
    }

    public ReservaTurismo(String codigo, String cliente, double tarifaDiaria, int diasAlquiler, double importeFinal,
                          LocalDate fechaInicio, LocalDate fechaDevolucionPrevista, LocalDate fechaDevolucionReal) {
        super(codigo, cliente, tarifaDiaria, diasAlquiler, importeFinal, fechaInicio, fechaDevolucionPrevista, fechaDevolucionReal);
    }

    @Override
    public void calcularImporteFinal() {
        double subtotal = tarifaDiaria * diasAlquiler;
        this.importeFinal = subtotal + (subtotal * IVA);
    }

    @Override
    protected LocalDate calcularFechaDevolucionPrevista() {
        return fechaInicio.plusDays(diasAlquiler); // Sin margen extra
    }

    @Override
    public String aFormatoFichero() {
        String fReal = (fechaDevolucionReal != null) ? fechaDevolucionReal.toString() : "NULL";
        return String.join(";", "TURISMO", codigo, cliente, String.valueOf(tarifaDiaria),
                String.valueOf(diasAlquiler), String.valueOf(importeFinal),
                fechaInicio.toString(), fechaDevolucionPrevista.toString(), fReal);
    }

    @Override
    public String toString() {
        return "TURISMO -> " + super.toString();
    }

}

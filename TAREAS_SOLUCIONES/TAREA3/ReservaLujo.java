package tarea3;

import java.time.LocalDate;

public class ReservaLujo extends Reserva {

	private static final double IVA = 0.21;
    private static final double SEGURO_PREMIUM = 100.0;
    private String choferAsignado;

    public ReservaLujo(String codigo, String cliente, double tarifaDiaria, int diasAlquiler, LocalDate fechaInicio, String choferAsignado) {
        super(codigo, cliente, tarifaDiaria, diasAlquiler, fechaInicio);
        this.choferAsignado = choferAsignado;
    }

    public ReservaLujo(String codigo, String cliente, double tarifaDiaria, int diasAlquiler, double importeFinal,
                       LocalDate fechaInicio, LocalDate fechaDevolucionPrevista, LocalDate fechaDevolucionReal, String choferAsignado) {
        super(codigo, cliente, tarifaDiaria, diasAlquiler, importeFinal, fechaInicio, fechaDevolucionPrevista, fechaDevolucionReal);
        this.choferAsignado = choferAsignado;
    }

    @Override
    public void calcularImporteFinal() {
        double subtotal = (tarifaDiaria * diasAlquiler) + SEGURO_PREMIUM;
        this.importeFinal = subtotal + (subtotal * IVA);
    }

    @Override
    protected LocalDate calcularFechaDevolucionPrevista() {
        return fechaInicio.plusDays(diasAlquiler + 2); // +2 días margen VIP
    }

    @Override
    public String aFormatoFichero() {
        String fReal = (fechaDevolucionReal != null) ? fechaDevolucionReal.toString() : "NULL";
        return String.join(";", "LUJO", codigo, cliente, String.valueOf(tarifaDiaria),
                String.valueOf(diasAlquiler), String.valueOf(importeFinal),
                fechaInicio.toString(), fechaDevolucionPrevista.toString(), fReal, choferAsignado);
    }

    @Override
    public String toString() {
        return "LUJO (Chófer: " + choferAsignado + ") -> " + super.toString();
    }

}

package tarea3;

import java.time.LocalDate;

public class ReservaElectrico extends Reserva {
	private static final double IVA = 0.21;
    private static final double DESCUENTO_ECO = 0.10;
    private boolean incluyeCableCarga;

    public ReservaElectrico(String codigo, String cliente, double tarifaDiaria, int diasAlquiler, LocalDate fechaInicio, boolean incluyeCableCarga) {
        super(codigo, cliente, tarifaDiaria, diasAlquiler, fechaInicio);
        this.incluyeCableCarga = incluyeCableCarga;
    }

    public ReservaElectrico(String codigo, String cliente, double tarifaDiaria, int diasAlquiler, double importeFinal,
                            LocalDate fechaInicio, LocalDate fechaDevolucionPrevista, LocalDate fechaDevolucionReal, boolean incluyeCableCarga) {
        super(codigo, cliente, tarifaDiaria, diasAlquiler, importeFinal, fechaInicio, fechaDevolucionPrevista, fechaDevolucionReal);
        this.incluyeCableCarga = incluyeCableCarga;
    }

    @Override
    public void calcularImporteFinal() {
        double base = tarifaDiaria * diasAlquiler;
        double conDescuento = base - (base * DESCUENTO_ECO);
        this.importeFinal = conDescuento + (conDescuento * IVA);
    }

    @Override
    protected LocalDate calcularFechaDevolucionPrevista() {
        return fechaInicio.plusDays(diasAlquiler + 1); // +1 día margen por recargas en ruta
    }

    @Override
    public String aFormatoFichero() {
        String fReal = (fechaDevolucionReal != null) ? fechaDevolucionReal.toString() : "NULL";
        return String.join(";", "ELECTRICO", codigo, cliente, String.valueOf(tarifaDiaria),
                String.valueOf(diasAlquiler), String.valueOf(importeFinal),
                fechaInicio.toString(), fechaDevolucionPrevista.toString(), fReal, String.valueOf(incluyeCableCarga));
    }

    @Override
    public String toString() {
        return "ELÉCTRICO (Cable: " + (incluyeCableCarga ? "Sí" : "No") + ") -> " + super.toString();
    }

}

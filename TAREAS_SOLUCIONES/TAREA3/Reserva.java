package tarea3;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public abstract class Reserva  implements Exportable {

	    protected String codigo;
	    protected String cliente;
	    protected double tarifaDiaria;
	    protected int diasAlquiler;
	    protected double importeFinal;
	    protected LocalDate fechaInicio;
	    protected LocalDate fechaDevolucionPrevista;
	    protected LocalDate fechaDevolucionReal;
	    protected EstadoReserva estado;

	    // Constructor para nuevas reservas
	    public Reserva(String codigo, String cliente, double tarifaDiaria, int diasAlquiler, LocalDate fechaInicio) {
	        this.codigo = codigo;
	        this.cliente = cliente;
	        this.tarifaDiaria = tarifaDiaria;
	        this.diasAlquiler = diasAlquiler;
	        this.fechaInicio = fechaInicio;
	        this.fechaDevolucionReal = null;
	        this.fechaDevolucionPrevista = calcularFechaDevolucionPrevista();
	        calcularImporteFinal();
	        actualizarEstado();
	    }

	    // Constructor para reconstruir reservas desde el fichero
	    public Reserva(String codigo, String cliente, double tarifaDiaria, int diasAlquiler, double importeFinal,
	                   LocalDate fechaInicio, LocalDate fechaDevolucionPrevista, LocalDate fechaDevolucionReal) {
	        this.codigo = codigo;
	        this.cliente = cliente;
	        this.tarifaDiaria = tarifaDiaria;
	        this.diasAlquiler = diasAlquiler;
	        this.importeFinal = importeFinal;
	        this.fechaInicio = fechaInicio;
	        this.fechaDevolucionPrevista = fechaDevolucionPrevista;
	        this.fechaDevolucionReal = fechaDevolucionReal;
	        actualizarEstado();
	    }

	    // Métodos abstractos que cada subclase implementará según sus reglas
	    public abstract void calcularImporteFinal();
	    protected abstract LocalDate calcularFechaDevolucionPrevista();

	    // Actualiza dinámicamente el estado según las fechas
	    public void actualizarEstado() {
	        if (this.fechaDevolucionReal != null) {
	            this.estado = EstadoReserva.FINALIZADA;
	        } else if (this.fechaDevolucionPrevista.isBefore(LocalDate.now())) {
	            this.estado = EstadoReserva.RETRASADA;
	        } else {
	            this.estado = EstadoReserva.ACTIVA;
	        }
	    }

	    public int diasParaDevolucion() {
	        return (int) ChronoUnit.DAYS.between(LocalDate.now(), this.fechaDevolucionPrevista);
	    }

	    public void cerrarReserva() {
	        calcularImporteFinal();
	        this.fechaDevolucionReal = LocalDate.now();
	        this.estado = EstadoReserva.FINALIZADA;
	    }

	    public void cerrarReserva(int dia, int mes, int anyo) {
	        calcularImporteFinal();
	        this.fechaDevolucionReal = LocalDate.of(anyo, mes, dia);
	        this.estado = EstadoReserva.FINALIZADA;
	    }

	    // Getters necesarios
	    public String getCodigo() { return codigo; }
	    public double getImporteFinal() { return importeFinal; }
	    public EstadoReserva getEstado() {
	        actualizarEstado();
	        return estado;
	    }

	    @Override
	    public String toString() {
	        actualizarEstado();
	        return String.format("[%s] Cliente: %s | Inicio: %s | Prevista: %s | Real: %s | Importe: %.2f€ | Estado: %s",
	                codigo, cliente, fechaInicio, fechaDevolucionPrevista,
	                (fechaDevolucionReal != null ? fechaDevolucionReal : "Pendiente"),
	                importeFinal, estado);
	    }
	}


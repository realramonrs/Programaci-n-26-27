package tarea3;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;

public class Principal {
    private static final String RUTA_FICHERO = "reservas.txt";
    private static final String REGEX_CODIGO = "^RES-\\d{4}-[A-Z]{2}$";
    private static ArrayList<Reserva> listaReservas = new ArrayList<>();
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        cargarDesdeFichero();

        int opcion = 0;
        do {
            mostrarMenu();
            opcion = leerEntero("Selecciona una opción: ");

            switch (opcion) {
                case 1 : registrarNuevaReserva(); 
                   break;
                case 2 : finalizarReserva();
                break;
                case 3 : listarPorTipo();
                break;
                case 4 : mostrarRetrasadas();
                break;
                case 5 : calcularFacturacionTotal();
                break;
                case 6 : System.out.println("Saliendo del sistema...");
                break;
                default : System.out.println("Opción no válida. Inténtalo de nuevo.");
                break;
            }
        } while (opcion != 6);
    }

    private static void mostrarMenu() {
        System.out.println("\n=== GESTIÓN DE RESERVAS FOMENTO RENT-A-CAR ===");
        System.out.println("1. Registrar nueva reserva");
        System.out.println("2. Finalizar / Devolver vehículo");
        System.out.println("3. Listar reservas por tipo");
        System.out.println("4. Mostrar reservas retrasadas");
        System.out.println("5. Calcular facturación total");
        System.out.println("6. Salir");
    }

    // --- OPERACIONES DE FICHERO ---

    private static void cargarDesdeFichero() {
        File fichero = new File(RUTA_FICHERO);
        if (!fichero.exists()) {
            return; // Si aún no existe, empezamos con la lista vacía
        }

        try (BufferedReader br = new BufferedReader(new FileReader(fichero))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) continue;
                String[] datos = linea.split(";");

                String tipo = datos[0];
                String codigo = datos[1];
                String cliente = datos[2];
                double tarifa = Double.parseDouble(datos[3]);
                int dias = Integer.parseInt(datos[4]);
                double importeFinal = Double.parseDouble(datos[5]);
                LocalDate fInicio = LocalDate.parse(datos[6]);
                LocalDate fPrevista = LocalDate.parse(datos[7]);
                LocalDate fReal = datos[8].equals("NULL") ? null : LocalDate.parse(datos[8]);

                switch (tipo) {
                    case "TURISMO" : 
                    	listaReservas.add(new ReservaTurismo(codigo, cliente, tarifa, dias, importeFinal, fInicio, fPrevista, fReal));
                        break;
                    case "FURGONETA" :
                    	listaReservas.add(new ReservaFurgoneta(codigo, cliente, tarifa, dias, importeFinal, fInicio, fPrevista, fReal, Double.parseDouble(datos[9])));
                        break;
                    case "ELECTRICO" :
                    	listaReservas.add(new ReservaElectrico(codigo, cliente, tarifa, dias, importeFinal, fInicio, fPrevista, fReal, Boolean.parseBoolean(datos[9])));
                        break;
                    case "LUJO" :
                    	listaReservas.add(new ReservaLujo(codigo, cliente, tarifa, dias, importeFinal, fInicio, fPrevista, fReal, datos[9]));
                        break;
                
                
                }
            }
            System.out.println("Se han cargado " + listaReservas.size() + " reservas desde el fichero.");
        } catch (Exception e) {
            System.out.println("Error al leer el fichero de reservas: " + e.getMessage());
        }
    }

    private static void guardarEnFichero() {
        try (BufferedWriter pw = new BufferedWriter(new FileWriter(RUTA_FICHERO, false))) {
            for (Reserva r : listaReservas) {
                pw.write(r.aFormatoFichero());
                pw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error al guardar en el fichero: " + e.getMessage());
        }
    }

    // --- OPCIONES DEL MENÚ ---

    private static void registrarNuevaReserva() {
        System.out.println("\n--- NUEVA RESERVA ---");
        System.out.println("Tipo de vehículo: 1. Turismo | 2. Furgoneta | 3. Eléctrico | 4. Lujo");
        int tipo = leerEntero("Elige tipo (1-4): ");
        if (tipo < 1 || tipo > 4) {
            System.out.println("Tipo de vehículo incorrecto.");
            return;
        }

        String codigo;
        while (true) {
            System.out.print("Código de reserva (Formato RES-9999-AA): ");
            codigo = sc.nextLine().trim().toUpperCase();
            if (!codigo.matches(REGEX_CODIGO)) {
                System.out.println("Formato inválido. Ejemplo válido: RES-2026-AB");
            } else if (buscarPorCodigo(codigo) != null) {
                System.out.println("Ya existe una reserva con ese código.");
            } else {
                break;
            }
        }

        System.out.print("Nombre del cliente: ");
        String cliente = sc.nextLine().trim();

        double tarifa = leerDouble("Tarifa diaria (€): ");
        int dias = leerEntero("Días de alquiler: ");
        LocalDate fechaInicio = leerFecha("Fecha de inicio (AAAA-MM-DD): ");

        Reserva nueva = null;
        switch (tipo) {
            case 1 -> nueva = new ReservaTurismo(codigo, cliente, tarifa, dias, fechaInicio);
            case 2 -> {
                double cap = leerDouble("Capacidad máxima de carga (kg): ");
                nueva = new ReservaFurgoneta(codigo, cliente, tarifa, dias, fechaInicio, cap);
            }
            case 3 -> {
                System.out.print("¿Incluye cable de carga rápida? (S/N): ");
                boolean cable = sc.nextLine().trim().equalsIgnoreCase("S");
                nueva = new ReservaElectrico(codigo, cliente, tarifa, dias, fechaInicio, cable);
            }
            case 4 -> {
                System.out.print("Nombre del chófer asignado (o 'Sin chófer'): ");
                String chofer = sc.nextLine().trim();
                nueva = new ReservaLujo(codigo, cliente, tarifa, dias, fechaInicio, chofer);
            }
        }

        listaReservas.add(nueva);
        guardarEnFichero();
        System.out.println("Reserva registrada y guardada correctamente:\n" + nueva);
    }

    private static void finalizarReserva() {
        System.out.print("\nIntroduce el código de la reserva a finalizar: ");
        String codigo = sc.nextLine().trim().toUpperCase();

        Reserva r = buscarPorCodigo(codigo);
        if (r == null) {
            System.out.println("No se encontró ninguna reserva con código " + codigo);
            return;
        }

        if (r.getEstado() == EstadoReserva.FINALIZADA) {
            System.out.println("Esta reserva ya está finalizada.");
            return;
        }

        r.calcularImporteFinal();
        System.out.printf("El importe total a abonar es: %.2f€\n", r.getImporteFinal());
        System.out.print("¿Confirmar devolución y cobro? (S/N): ");
        if (!sc.nextLine().trim().equalsIgnoreCase("S")) {
            System.out.println("Operación cancelada.");
            return;
        }

        System.out.print("¿Registrar con fecha de hoy? (S = Hoy / N = Introducir fecha manual): ");
        if (sc.nextLine().trim().equalsIgnoreCase("S")) {
            r.cerrarReserva();
        } else {
            int dia = leerEntero("Día: ");
            int mes = leerEntero("Mes: ");
            int anyo = leerEntero("Año: ");
            try {
                r.cerrarReserva(dia, mes, anyo);
            } catch (Exception e) {
                System.out.println("Fecha introducida no válida. Se cancela el cierre.");
                return;
            }
        }

        guardarEnFichero();
        System.out.println("Reserva finalizada correctamente.");
    }

    private static void listarPorTipo() {
        System.out.println("\nTipo a filtrar: 1. Turismo | 2. Furgoneta | 3. Eléctrico | 4. Lujo");
        int tipo = leerEntero("Selecciona tipo: ");

        boolean encontrada = false;
        for (Reserva r : listaReservas) {
            if ((tipo == 1 && r instanceof ReservaTurismo) ||
                (tipo == 2 && r instanceof ReservaFurgoneta) ||
                (tipo == 3 && r instanceof ReservaElectrico) ||
                (tipo == 4 && r instanceof ReservaLujo)) {
                System.out.println(r);
                encontrada = true;
            }
        }

        if (!encontrada) {
            System.out.println("No hay reservas registradas de ese tipo.");
        }
    }

    private static void mostrarRetrasadas() {
        System.out.println("\n--- RESERVAS RETRASADAS ---");
        boolean hayRetrasadas = false;
        for (Reserva r : listaReservas) {
            if (r.getEstado() == EstadoReserva.RETRASADA) {
                System.out.println(r + " (Retraso de " + Math.abs(r.diasParaDevolucion()) + " días)");
                hayRetrasadas = true;
            }
        }

        if (!hayRetrasadas) {
            System.out.println("No hay ninguna reserva retrasada actualmente.");
        }
    }

    private static void calcularFacturacionTotal() {
        double total = 0;
        int contador = 0;
        for (Reserva r : listaReservas) {
            if (r.getEstado() == EstadoReserva.FINALIZADA) {
                total += r.getImporteFinal();
                contador++;
            }
        }
        System.out.printf("\nFacturación total acumulada (%d reservas finalizadas): %.2f€\n", contador, total);
    }

    // --- MÉTODOS AUXILIARES Y VALIDACIÓN ---

    private static Reserva buscarPorCodigo(String codigo) {
        for (Reserva r : listaReservas) {
            if (r.getCodigo().equalsIgnoreCase(codigo)) {
                return r;
            }
        }
        return null;
    }

    private static int leerEntero(String mensaje) {
        while (true) {
            try {
                System.out.print(mensaje);
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Error: Debes introducir un número entero válido.");
            }
        }
    }

    private static double leerDouble(String mensaje) {
        while (true) {
            try {
                System.out.print(mensaje);
                return Double.parseDouble(sc.nextLine().trim().replace(",", "."));
            } catch (NumberFormatException e) {
                System.out.println("Error: Debes introducir un número decimal válido.");
            }
        }
    }

    private static LocalDate leerFecha(String mensaje) {
        while (true) {
            try {
                System.out.print(mensaje);
                return LocalDate.parse(sc.nextLine().trim());
            } catch (DateTimeParseException e) {
                System.out.println("Error: Formato de fecha incorrecto. Usa AAAA-MM-DD (ej. 2026-11-20).");
            }
        }
    }
}

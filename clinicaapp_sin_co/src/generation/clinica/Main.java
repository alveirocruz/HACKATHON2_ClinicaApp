package generation.clinica;

import generation.clinica.datos.DatosCSV;
import generation.clinica.model.*;
import generation.clinica.service.ClinicaService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        ClinicaService servicio = new ClinicaService();
        DatosCSV.cargar(servicio);

        int opcion;

        do {
            mostrarMenu();
            opcion = leerEntero("Elige una opción: ");
            ejecutarOpcion(opcion, servicio);
        } while (opcion != 0);

        DatosCSV.guardar(servicio);
        System.out.println("Hasta pronto. Datos guardados.");
    }

    private static void mostrarMenu() {
        System.out.println();
        System.out.println("========================================");
        System.out.println("          CLINICAAPP — MENÚ");
        System.out.println("========================================");
        System.out.println("1. Registrar paciente");
        System.out.println("2. Registrar médico");
        System.out.println("3. Asignar turno");
        System.out.println("4. Listar turnos del día");
        System.out.println("5. Cancelar turno");
        System.out.println("6. Ver turnos por médico");
        System.out.println("7. Ver turnos por paciente");
        System.out.println("8. Cambiar estado de turno");
        System.out.println("9. Listar pacientes");
        System.out.println("10. Listar médicos");
        System.out.println("0. Salir");
        System.out.println("========================================");
    }

    private static void ejecutarOpcion(int opcion, ClinicaService servicio) {
        try {
            switch (opcion) {
                case 1 -> registrarPaciente(servicio);
                case 2 -> registrarMedico(servicio);
                case 3 -> asignarTurno(servicio);
                case 4 -> listarTurnosDelDia(servicio);
                case 5 -> cancelarTurno(servicio);
                case 6 -> verTurnosPorMedico(servicio);
                case 7 -> verTurnosPorPaciente(servicio);
                case 8 -> cambiarEstadoTurno(servicio);
                case 9 -> servicio.listarPacientes();
                case 10 -> servicio.listarMedicos();
                case 0 -> { }
                default -> System.out.println("Opción inválida.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void registrarPaciente(ClinicaService servicio) {
        String cedula = leerTexto("Cédula: ");
        String nombre = leerTexto("Nombre: ");
        String apellido = leerTexto("Apellido: ");
        String telefono = leerTexto("Teléfono: ");

        Paciente paciente = new Paciente(cedula, nombre, apellido, telefono);
        servicio.registrarPaciente(paciente);
    }

    private static void registrarMedico(ClinicaService servicio) {
        String nombre = leerTexto("Nombre: ");
        String apellido = leerTexto("Apellido: ");
        Especialidad especialidad = leerEspecialidad();

        Medico medico = new Medico(nombre, apellido, especialidad);
        servicio.registrarMedico(medico);
    }

    private static void asignarTurno(ClinicaService servicio) {
        String cedula = leerTexto("Cédula del paciente: ");
        Paciente paciente = servicio.buscarPorCedula(cedula);

        if (paciente == null) {
            System.out.println("Paciente no encontrado.");
            return;
        }

        String nombreMedico = leerTexto("Nombre del médico: ");
        String apellidoMedico = leerTexto("Apellido del médico: ");
        Medico medico = servicio.buscarPorNombreApellido(nombreMedico, apellidoMedico);

        if (medico == null) {
            System.out.println("Médico no encontrado.");
            return;
        }

        LocalDateTime fechaHora = leerFechaHora();
        Turno turno = new Turno(paciente, medico, fechaHora);
        servicio.asignarTurno(turno);
    }

    private static void listarTurnosDelDia(ClinicaService servicio) {
        int anio = leerEntero("Año: ");
        int mes = leerEntero("Mes: ");
        int dia = leerEntero("Día: ");

        LocalDate fecha = LocalDate.of(anio, mes, dia);
        imprimirTurnos(servicio.listarTurnosDelDia(fecha));
    }

    private static void cancelarTurno(ClinicaService servicio) {
        int idTurno = leerEntero("Id del turno: ");
        servicio.cancelarTurno(idTurno);
    }

    private static void verTurnosPorMedico(ClinicaService servicio) {
        String nombre = leerTexto("Nombre del médico: ");
        String apellido = leerTexto("Apellido del médico: ");

        Medico medico = servicio.buscarPorNombreApellido(nombre, apellido);

        if (medico == null) {
            System.out.println("Médico no encontrado.");
            return;
        }

        imprimirTurnos(servicio.buscarPorMedico(medico));
    }

    private static void verTurnosPorPaciente(ClinicaService servicio) {
        String cedula = leerTexto("Cédula del paciente: ");
        Paciente paciente = servicio.buscarPorCedula(cedula);

        if (paciente == null) {
            System.out.println("Paciente no encontrado.");
            return;
        }

        imprimirTurnos(servicio.buscarPorPaciente(paciente));
    }

    private static void cambiarEstadoTurno(ClinicaService servicio) {
        int idTurno = leerEntero("Id del turno: ");
        EstadoTurno estado = leerEstadoTurno();

        servicio.cambiarEstadoTurno(idTurno, estado);
    }

    private static LocalDateTime leerFechaHora() {
        int anio = leerEntero("Año: ");
        int mes = leerEntero("Mes: ");
        int dia = leerEntero("Día: ");
        int hora = leerEntero("Hora: ");
        int minuto = leerEntero("Minuto: ");

        return LocalDateTime.of(anio, mes, dia, hora, minuto);
    }

    private static Especialidad leerEspecialidad() {
        System.out.println("Especialidades disponibles:");
        for (Especialidad especialidad : Especialidad.values()) {
            System.out.println("- " + especialidad);
        }

        String valor = leerTexto("Especialidad: ");
        return Especialidad.valueOf(valor.trim().toUpperCase());
    }

    private static EstadoTurno leerEstadoTurno() {
        System.out.println("Estados disponibles:");
        for (EstadoTurno estado : EstadoTurno.values()) {
            System.out.println("- " + estado);
        }

        String valor = leerTexto("Nuevo estado: ");
        return EstadoTurno.valueOf(valor.trim().toUpperCase());
    }

    private static void imprimirTurnos(List<Turno> turnos) {
        if (turnos.isEmpty()) {
            System.out.println("No hay turnos para mostrar.");
            return;
        }

        for (Turno turno : turnos) {
            System.out.println(turno);
        }
    }

    private static String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine().trim();
    }

    private static int leerEntero(String mensaje) {
        while (true) {
            try {
                System.out.print(mensaje);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Debes ingresar un número válido.");
            }
        }
    }
}

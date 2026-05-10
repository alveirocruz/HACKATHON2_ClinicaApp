package generation.clinica.service;

import generation.clinica.interfaces.Consultable;
import generation.clinica.model.EstadoTurno;
import generation.clinica.model.Medico;
import generation.clinica.model.Paciente;
import generation.clinica.model.Turno;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ClinicaService implements Consultable {
    private final List<Paciente> pacientes = new ArrayList<>();
    private final List<Medico> medicos = new ArrayList<>();
    private final List<Turno> turnos = new ArrayList<>();

    public List<Paciente> getPacientes() {
        return pacientes;
    }

    public List<Medico> getMedicos() {
        return medicos;
    }

    public List<Turno> getTurnos() {
        return turnos;
    }

    public void registrarPaciente(Paciente paciente) {
        if (!paciente.esValido()) {
            System.out.println("Paciente inválido.");
            return;
        }

        if (pacientes.contains(paciente)) {
            System.out.println("Ya existe un paciente con esa cédula.");
            return;
        }

        paciente.setId(generarIdPaciente());
        pacientes.add(paciente);
        System.out.println("Paciente registrado: " + paciente.getDatosRegistro());
    }

    public Paciente buscarPorCedula(String cedula) {
        for (Paciente paciente : pacientes) {
            if (paciente.getCedula().equals(cedula)) {
                return paciente;
            }
        }
        return null;
    }

    public void listarPacientes() {
        if (pacientes.isEmpty()) {
            System.out.println("No hay pacientes registrados.");
            return;
        }

        pacientes.stream()
                .sorted(Comparator.comparing(Paciente::getApellido).thenComparing(Paciente::getNombre))
                .forEach(System.out::println);
    }

    public void registrarMedico(Medico medico) {
        if (!medico.esValido()) {
            System.out.println("Médico inválido.");
            return;
        }

        if (medicos.contains(medico)) {
            System.out.println("Ya existe un médico con ese nombre y apellido.");
            return;
        }

        medico.setId(generarIdMedico());
        medicos.add(medico);
        System.out.println("Médico registrado: " + medico.getDatosRegistro());
    }

    public Medico buscarPorNombreApellido(String nombre, String apellido) {
        for (Medico medico : medicos) {
            if (medico.getNombre().equalsIgnoreCase(nombre)
                    && medico.getApellido().equalsIgnoreCase(apellido)) {
                return medico;
            }
        }
        return null;
    }

    public void listarMedicos() {
        if (medicos.isEmpty()) {
            System.out.println("No hay médicos registrados.");
            return;
        }

        medicos.stream()
                .sorted(Comparator.comparing(Medico::getEspecialidad).thenComparing(Medico::getApellido))
                .forEach(System.out::println);
    }

    public void asignarTurno(Turno turno) {
        Paciente pacienteExistente = buscarPorCedula(turno.getPaciente().getCedula());
        Medico medicoExistente = buscarPorNombreApellido(
                turno.getMedico().getNombre(),
                turno.getMedico().getApellido()
        );

        if (pacienteExistente == null) {
            System.out.println("El paciente no existe.");
            return;
        }

        if (medicoExistente == null) {
            System.out.println("El médico no existe.");
            return;
        }

        if (turnos.contains(turno)) {
            System.out.println("El médico ya tiene un turno en esa fecha y hora.");
            return;
        }

        turno.setId(generarIdTurno());
        turnos.add(turno);
        System.out.println("Turno asignado: " + turno);
    }

    public void cancelarTurno(int idTurno) {
        Turno turno = buscarTurnoPorId(idTurno);

        if (turno == null) {
            System.out.println("Turno no encontrado.");
            return;
        }

        if (turno.getEstado() == EstadoTurno.ATENDIDO || turno.getEstado() == EstadoTurno.CANCELADO) {
            System.out.println("No se puede cancelar un turno atendido o cancelado.");
            return;
        }

        turno.setEstado(EstadoTurno.CANCELADO);
        System.out.println("Turno cancelado.");
    }

    public void cambiarEstadoTurno(int idTurno, EstadoTurno nuevoEstado) {
        Turno turno = buscarTurnoPorId(idTurno);

        if (turno == null) {
            System.out.println("Turno no encontrado.");
            return;
        }

        turno.setEstado(nuevoEstado);
        System.out.println("Estado actualizado a: " + nuevoEstado);
    }

    @Override
    public List<Turno> listarTurnosDelDia(LocalDate fecha) {
        return turnos.stream()
                .filter(turno -> turno.getFechaHora().toLocalDate().equals(fecha))
                .sorted(Comparator.comparing(Turno::getFechaHora))
                .toList();
    }

    @Override
    public List<Turno> buscarPorMedico(Medico medico) {
        return turnos.stream()
                .filter(turno -> turno.getMedico().equals(medico))
                .sorted(Comparator.comparing(Turno::getFechaHora))
                .toList();
    }

    @Override
    public List<Turno> buscarPorPaciente(Paciente paciente) {
        return turnos.stream()
                .filter(turno -> turno.getPaciente().equals(paciente))
                .sorted(Comparator.comparing(Turno::getFechaHora))
                .toList();
    }

    private Turno buscarTurnoPorId(int idTurno) {
        for (Turno turno : turnos) {
            if (turno.getId() == idTurno) {
                return turno;
            }
        }
        return null;
    }

    private int generarIdPaciente() {
        return pacientes.stream().mapToInt(Paciente::getId).max().orElse(0) + 1;
    }

    private int generarIdMedico() {
        return medicos.stream().mapToInt(Medico::getId).max().orElse(0) + 1;
    }

    private int generarIdTurno() {
        return turnos.stream().mapToInt(Turno::getId).max().orElse(0) + 1;
    }
}

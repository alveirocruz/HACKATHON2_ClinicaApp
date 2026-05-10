package generation.clinica.interfaces;

import generation.clinica.model.Medico;
import generation.clinica.model.Paciente;
import generation.clinica.model.Turno;

import java.time.LocalDate;
import java.util.List;

public interface Consultable {
    List<Turno> listarTurnosDelDia(LocalDate fecha);
    List<Turno> buscarPorMedico(Medico medico);
    List<Turno> buscarPorPaciente(Paciente paciente);
}

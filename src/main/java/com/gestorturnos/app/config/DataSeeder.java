package com.gestorturnos.app.config;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import com.gestorturnos.app.entities.Cliente;
import com.gestorturnos.app.entities.Especialidad;
import com.gestorturnos.app.entities.EstadoTurno;
import com.gestorturnos.app.entities.Profesional;
import com.gestorturnos.app.entities.Turno;
import com.gestorturnos.app.services.IClienteService;
import com.gestorturnos.app.services.IEspecialidadService;
import com.gestorturnos.app.services.IProfesionalService;
import com.gestorturnos.app.services.ITurnoService;

/**
 * Carga inicial de datos de prueba para desarrollo cuando la agenda de turnos está vacía.
 */
@Component
@Profile("!test")
public class DataSeeder implements CommandLineRunner {

	private final IEspecialidadService especialidadService;
	private final IProfesionalService profesionalService;
	private final IClienteService clienteService;
	private final ITurnoService turnoService;

	public DataSeeder(IEspecialidadService especialidadService, IProfesionalService profesionalService,
			IClienteService clienteService, ITurnoService turnoService) {
		this.especialidadService = especialidadService;
		this.profesionalService = profesionalService;
		this.clienteService = clienteService;
		this.turnoService = turnoService;
	}

	@Override
	public void run(String... args) {
		if (!turnoService.findAll(PageRequest.of(0, 1)).isEmpty()) {
			return;
		}

		Especialidad clinica = obtenerOCrearEspecialidad("Clínica Médica", "Atención médica general y controles");
		Especialidad cardiologia = obtenerOCrearEspecialidad("Cardiología", "Diagnóstico y control cardiovascular");
		Especialidad pediatria = obtenerOCrearEspecialidad("Pediatría", "Atención integral de niños y adolescentes");
		Especialidad dermatologia = obtenerOCrearEspecialidad("Dermatología", "Cuidado y patologías de la piel");
		Especialidad traumatologia = obtenerOCrearEspecialidad("Traumatología", "Lesiones óseas, musculares y articulares");

		Profesional p1 = obtenerOCrearProfesional("Laura", "Méndez", "MN-10421", clinica);
		Profesional p2 = obtenerOCrearProfesional("Martín", "Sosa", "MN-20854", cardiologia);
		Profesional p3 = obtenerOCrearProfesional("Carolina", "Ríos", "MN-31902", pediatria);
		Profesional p4 = obtenerOCrearProfesional("Federico", "Luna", "MN-42715", dermatologia);
		Profesional p5 = obtenerOCrearProfesional("Valeria", "Paz", "MN-53180", traumatologia);

		List<Cliente> clientes = List.of(
				obtenerOCrearCliente("Juan", "García", "28451920", "juan.garcia@mail.com", "11-4521-8890"),
				obtenerOCrearCliente("María", "Fernández", "30112458", "maria.fernandez@mail.com", "11-4890-3312"),
				obtenerOCrearCliente("Lucas", "Rodríguez", "31894012", "lucas.rodriguez@mail.com", "11-5120-4478"),
				obtenerOCrearCliente("Sofía", "Martínez", "33540219", "sofia.martinez@mail.com", "11-5678-9012"),
				obtenerOCrearCliente("Diego", "López", "34901823", "diego.lopez@mail.com", "11-6234-1190"),
				obtenerOCrearCliente("Camila", "Pérez", "35678214", "camila.perez@mail.com", "11-6789-2245"),
				obtenerOCrearCliente("Tomás", "Gómez", "37120495", "tomas.gomez@mail.com", "11-3901-7754"),
				obtenerOCrearCliente("Valentina", "Díaz", "38945102", "valentina.diaz@mail.com", "11-4412-6630"),
				obtenerOCrearCliente("Mateo", "Álvarez", "40123876", "mateo.alvarez@mail.com", "11-5980-1122"),
				obtenerOCrearCliente("Lucía", "Romero", "41765320", "lucia.romero@mail.com", "11-6455-8801"));

		LocalDate hoy = LocalDate.now();
		List<Turno> turnos = List.of(
				new Turno(null, hoy.minusDays(2), LocalTime.of(9, 0), "Control clínico anual", EstadoTurno.ATENDIDO, clientes.get(0), p1),
				new Turno(null, hoy.minusDays(1), LocalTime.of(10, 30), "Electrocardiograma de rutina", EstadoTurno.ATENDIDO, clientes.get(1), p2),
				new Turno(null, hoy, LocalTime.of(9, 0), "Chequeo pediátrico", EstadoTurno.PENDIENTE, clientes.get(2), p3),
				new Turno(null, hoy, LocalTime.of(10, 0), "Consulta por alergia cutánea", EstadoTurno.PENDIENTE, clientes.get(3), p4),
				new Turno(null, hoy, LocalTime.of(11, 30), "Dolor en rodilla derecha", EstadoTurno.PENDIENTE, clientes.get(4), p5),
				new Turno(null, hoy, LocalTime.of(15, 0), "Revisión de estudios de laboratorio", EstadoTurno.CANCELADO, clientes.get(5), p1),
				new Turno(null, hoy.plusDays(1), LocalTime.of(9, 30), "Control de presión arterial", EstadoTurno.PENDIENTE, clientes.get(6), p2),
				new Turno(null, hoy.plusDays(1), LocalTime.of(14, 0), "Vacunación y control de peso", EstadoTurno.PENDIENTE, clientes.get(7), p3),
				new Turno(null, hoy.plusDays(2), LocalTime.of(11, 0), "Control de lunares", EstadoTurno.PENDIENTE, clientes.get(8), p4),
				new Turno(null, hoy.plusDays(3), LocalTime.of(16, 30), "Rehabilitación post esguince", EstadoTurno.PENDIENTE, clientes.get(9), p5));

		turnos.forEach(turnoService::save);
	}

	private Especialidad obtenerOCrearEspecialidad(String nombre, String descripcion) {
		return especialidadService.findByNombre(nombre)
				.orElseGet(() -> especialidadService.save(new Especialidad(null, nombre, descripcion)));
	}

	private Profesional obtenerOCrearProfesional(String nombre, String apellido, String matricula,
			Especialidad especialidad) {
		return profesionalService.findByMatricula(matricula)
				.orElseGet(() -> profesionalService.save(
						new Profesional(null, nombre, apellido, matricula, especialidad)));
	}

	private Cliente obtenerOCrearCliente(String nombre, String apellido, String dni, String email, String telefono) {
		return clienteService.findByDni(dni)
				.or(() -> clienteService.findByEmail(email))
				.orElseGet(() -> clienteService.save(
						new Cliente(null, nombre, apellido, dni, email, telefono, null, null)));
	}
}

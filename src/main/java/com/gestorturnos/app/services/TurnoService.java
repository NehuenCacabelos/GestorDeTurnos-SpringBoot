package com.gestorturnos.app.services;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gestorturnos.app.entities.EstadoTurno;
import com.gestorturnos.app.entities.Turno;
import com.gestorturnos.app.repositories.ITurnoRepository;

/**
 * Implementación del servicio de turnos con control de superposición horaria y gestión de estados.
 */
@Service
@Transactional(readOnly = true)
public class TurnoService implements ITurnoService {

	private final ITurnoRepository turnoRepository;

	public TurnoService(ITurnoRepository turnoRepository) {
		this.turnoRepository = turnoRepository;
	}

	@Override
	@Transactional
	public Turno save(Turno turno) {
		if (turno.getEstado() == null) {
			turno.setEstado(EstadoTurno.PENDIENTE);
		}
		if (turno.getEstado() != EstadoTurno.CANCELADO) {
			validarDisponibilidadHoraria(turno);
		}
		return turnoRepository.save(turno);
	}

	@Override
	public List<Turno> findAll() {
		return turnoRepository.findAll();
	}

	@Override
	public Page<Turno> findAll(Pageable pageable) {
		return turnoRepository.findAll(pageable);
	}

	@Override
	public Optional<Turno> findById(Long id) {
		return turnoRepository.findById(id);
	}

	@Override
	public Page<Turno> findByEstado(EstadoTurno estado, Pageable pageable) {
		return turnoRepository.findByEstado(estado, pageable);
	}

	@Override
	public Page<Turno> findByFecha(LocalDate fecha, Pageable pageable) {
		return turnoRepository.findByFecha(fecha, pageable);
	}

	@Override
	public Page<Turno> findByClienteId(Long clienteId, Pageable pageable) {
		return turnoRepository.findByClienteId(clienteId, pageable);
	}

	@Override
	public Page<Turno> findByProfesionalId(Long profesionalId, Pageable pageable) {
		return turnoRepository.findByProfesionalId(profesionalId, pageable);
	}

	@Override
	@Transactional
	public Turno cambiarEstado(Long id, EstadoTurno nuevoEstado) {
		if (nuevoEstado == null) {
			throw new ReglaNegocioException("El nuevo estado del turno es obligatorio.");
		}
		Turno turno = turnoRepository.findById(id)
				.orElseThrow(() -> new ReglaNegocioException("No se encontró el turno con ID: " + id));
		turno.setEstado(nuevoEstado);
		if (nuevoEstado != EstadoTurno.CANCELADO) {
			validarDisponibilidadHoraria(turno);
		}
		return turnoRepository.save(turno);
	}

	@Override
	@Transactional
	public void deleteById(Long id) {
		if (!turnoRepository.existsById(id)) {
			throw new ReglaNegocioException("No se encontró el turno con ID: " + id);
		}
		turnoRepository.deleteById(id);
	}

	private void validarDisponibilidadHoraria(Turno turno) {
		if (turno.getProfesional() == null || turno.getProfesional().getId() == null) {
			throw new ReglaNegocioException("Debe seleccionar un profesional válido para el turno.");
		}
		Long profesionalId = turno.getProfesional().getId();
		Long turnoId = turno.getId();
		boolean horarioOcupado = (turnoId == null)
				? turnoRepository.existsByProfesionalIdAndFechaAndHoraAndEstadoNot(
						profesionalId, turno.getFecha(), turno.getHora(), EstadoTurno.CANCELADO)
				: turnoRepository.existsByProfesionalIdAndFechaAndHoraAndEstadoNotAndIdNot(
						profesionalId, turno.getFecha(), turno.getHora(), EstadoTurno.CANCELADO, turnoId);
		if (horarioOcupado) {
			throw new ReglaNegocioException("El profesional ya tiene un turno asignado en esa fecha y hora.");
		}
	}
}

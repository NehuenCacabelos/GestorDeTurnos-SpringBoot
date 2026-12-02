package com.gestorturnos.app.services;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.gestorturnos.app.entities.EstadoTurno;
import com.gestorturnos.app.entities.Turno;

/**
 * Contrato de servicio para la gestión de turnos, filtros y control de disponibilidad.
 */
public interface ITurnoService extends IService<Turno> {

	Page<Turno> findAll(Pageable pageable);

	Page<Turno> findByEstado(EstadoTurno estado, Pageable pageable);

	Page<Turno> findByFecha(LocalDate fecha, Pageable pageable);

	Page<Turno> findByClienteId(Long clienteId, Pageable pageable);

	Page<Turno> findByProfesionalId(Long profesionalId, Pageable pageable);

	Turno cambiarEstado(Long id, EstadoTurno nuevoEstado);
}

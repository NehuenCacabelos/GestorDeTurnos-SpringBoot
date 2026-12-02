package com.gestorturnos.app.repositories;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.gestorturnos.app.entities.EstadoTurno;
import com.gestorturnos.app.entities.Turno;

@Repository
public interface ITurnoRepository extends JpaRepository<Turno, Long> {

	boolean existsByProfesionalIdAndFechaAndHoraAndEstadoNot(Long profesionalId, LocalDate fecha, LocalTime hora,
			EstadoTurno estado);

	boolean existsByProfesionalIdAndFechaAndHoraAndEstadoNotAndIdNot(Long profesionalId, LocalDate fecha,
			LocalTime hora, EstadoTurno estado, Long id);

	Page<Turno> findByEstado(EstadoTurno estado, Pageable pageable);

	Page<Turno> findByFecha(LocalDate fecha, Pageable pageable);

	Page<Turno> findByClienteId(Long clienteId, Pageable pageable);

	Page<Turno> findByProfesionalId(Long profesionalId, Pageable pageable);
}

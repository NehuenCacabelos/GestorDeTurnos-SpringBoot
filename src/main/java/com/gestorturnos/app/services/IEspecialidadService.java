package com.gestorturnos.app.services;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.gestorturnos.app.entities.Especialidad;

/**
 * Contrato de servicio para la gestión de especialidades médicas o profesionales.
 */
public interface IEspecialidadService extends IService<Especialidad> {

	Page<Especialidad> findAll(Pageable pageable);

	Optional<Especialidad> findByNombre(String nombre);
}

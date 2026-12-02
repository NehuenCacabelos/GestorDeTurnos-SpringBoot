package com.gestorturnos.app.services;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.gestorturnos.app.entities.Profesional;

/**
 * Contrato de servicio para la gestión de profesionales y su vinculación con especialidades.
 */
public interface IProfesionalService extends IService<Profesional> {

	Page<Profesional> findAll(Pageable pageable);

	Optional<Profesional> findByMatricula(String matricula);

	List<Profesional> findByEspecialidadId(Long especialidadId);
}

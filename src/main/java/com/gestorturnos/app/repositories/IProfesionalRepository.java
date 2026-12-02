package com.gestorturnos.app.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.gestorturnos.app.entities.Profesional;

@Repository
public interface IProfesionalRepository extends JpaRepository<Profesional, Long> {

	Optional<Profesional> findByMatricula(String matricula);

	boolean existsByMatricula(String matricula);

	boolean existsByMatriculaAndIdNot(String matricula, Long id);

	List<Profesional> findByEspecialidadId(Long especialidadId);
}

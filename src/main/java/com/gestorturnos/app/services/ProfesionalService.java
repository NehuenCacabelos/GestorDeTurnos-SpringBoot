package com.gestorturnos.app.services;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gestorturnos.app.entities.Profesional;
import com.gestorturnos.app.repositories.IProfesionalRepository;

/**
 * Implementación del servicio de profesionales con validación de matrícula única y soporte transaccional.
 */
@Service
@Transactional(readOnly = true)
public class ProfesionalService implements IProfesionalService {

	private final IProfesionalRepository profesionalRepository;

	public ProfesionalService(IProfesionalRepository profesionalRepository) {
		this.profesionalRepository = profesionalRepository;
	}

	@Override
	@Transactional
	public Profesional save(Profesional profesional) {
		Long id = profesional.getId();
		boolean matriculaDuplicada = (id == null)
				? profesionalRepository.existsByMatricula(profesional.getMatricula())
				: profesionalRepository.existsByMatriculaAndIdNot(profesional.getMatricula(), id);
		if (matriculaDuplicada) {
			throw new ReglaNegocioException(
					"Ya existe un profesional registrado con la matrícula: " + profesional.getMatricula());
		}
		return profesionalRepository.save(profesional);
	}

	@Override
	public List<Profesional> findAll() {
		return profesionalRepository.findAll();
	}

	@Override
	public Page<Profesional> findAll(Pageable pageable) {
		return profesionalRepository.findAll(pageable);
	}

	@Override
	public Optional<Profesional> findById(Long id) {
		return profesionalRepository.findById(id);
	}

	@Override
	public Optional<Profesional> findByMatricula(String matricula) {
		return profesionalRepository.findByMatricula(matricula);
	}

	@Override
	public List<Profesional> findByEspecialidadId(Long especialidadId) {
		return profesionalRepository.findByEspecialidadId(especialidadId);
	}

	@Override
	@Transactional
	public void deleteById(Long id) {
		if (!profesionalRepository.existsById(id)) {
			throw new ReglaNegocioException("No se encontró el profesional con ID: " + id);
		}
		profesionalRepository.deleteById(id);
	}
}

package com.gestorturnos.app.services;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gestorturnos.app.entities.Especialidad;
import com.gestorturnos.app.repositories.IEspecialidadRepository;

/**
 * Implementación del servicio de especialidades con validación de nombre único y soporte transaccional.
 */
@Service
@Transactional(readOnly = true)
public class EspecialidadService implements IEspecialidadService {

	private final IEspecialidadRepository especialidadRepository;

	public EspecialidadService(IEspecialidadRepository especialidadRepository) {
		this.especialidadRepository = especialidadRepository;
	}

	@Override
	@Transactional
	public Especialidad save(Especialidad especialidad) {
		Long id = especialidad.getId();
		boolean nombreDuplicado = (id == null)
				? especialidadRepository.existsByNombreIgnoreCase(especialidad.getNombre())
				: especialidadRepository.existsByNombreIgnoreCaseAndIdNot(especialidad.getNombre(), id);
		if (nombreDuplicado) {
			throw new ReglaNegocioException(
					"Ya existe una especialidad registrada con el nombre: " + especialidad.getNombre());
		}
		return especialidadRepository.save(especialidad);
	}

	@Override
	public List<Especialidad> findAll() {
		return especialidadRepository.findAll();
	}

	@Override
	public Page<Especialidad> findAll(Pageable pageable) {
		return especialidadRepository.findAll(pageable);
	}

	@Override
	public Optional<Especialidad> findById(Long id) {
		return especialidadRepository.findById(id);
	}

	@Override
	public Optional<Especialidad> findByNombre(String nombre) {
		return especialidadRepository.findByNombreIgnoreCase(nombre);
	}

	@Override
	@Transactional
	public void deleteById(Long id) {
		if (!especialidadRepository.existsById(id)) {
			throw new ReglaNegocioException("No se encontró la especialidad con ID: " + id);
		}
		especialidadRepository.deleteById(id);
	}
}

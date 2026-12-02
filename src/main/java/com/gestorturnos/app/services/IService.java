package com.gestorturnos.app.services;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz genérica base para la capa de servicios con operaciones CRUD comunes.
 *
 * @param <T> Tipo de la entidad gestionada por el servicio.
 */
public interface IService<T> {

	T save(T entidad);

	List<T> findAll();

	Optional<T> findById(Long id);

	void deleteById(Long id);
}

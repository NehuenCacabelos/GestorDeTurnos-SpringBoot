package com.gestorturnos.app.services;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.gestorturnos.app.entities.Cliente;

/**
 * Contrato de servicio para la gestión de clientes, paginación y búsquedas.
 */
public interface IClienteService extends IService<Cliente> {

	Page<Cliente> findAll(Pageable pageable);

	Optional<Cliente> findByEmail(String email);

	Optional<Cliente> findByDni(String dni);

	Page<Cliente> buscarPorDni(String dni, Pageable pageable);

	Page<Cliente> buscarPorNombreOApellido(String texto, Pageable pageable);
}

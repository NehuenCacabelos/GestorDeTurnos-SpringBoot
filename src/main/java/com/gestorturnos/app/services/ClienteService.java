package com.gestorturnos.app.services;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gestorturnos.app.entities.Cliente;
import com.gestorturnos.app.repositories.IClienteRepository;

/**
 * Implementación del servicio de clientes con validaciones de unicidad y soporte transaccional.
 */
@Service
@Transactional(readOnly = true)
public class ClienteService implements IClienteService {

	private final IClienteRepository clienteRepository;

	public ClienteService(IClienteRepository clienteRepository) {
		this.clienteRepository = clienteRepository;
	}

	@Override
	@Transactional
	public Cliente save(Cliente cliente) {
		validarUnicidad(cliente);
		return clienteRepository.save(cliente);
	}

	@Override
	public List<Cliente> findAll() {
		return clienteRepository.findAll();
	}

	@Override
	public Page<Cliente> findAll(Pageable pageable) {
		return clienteRepository.findAll(pageable);
	}

	@Override
	public Optional<Cliente> findById(Long id) {
		return clienteRepository.findById(id);
	}

	@Override
	public Optional<Cliente> findByEmail(String email) {
		return clienteRepository.findByEmail(email);
	}

	@Override
	public Optional<Cliente> findByDni(String dni) {
		return clienteRepository.findByDni(dni);
	}

	@Override
	public Page<Cliente> buscarPorDni(String dni, Pageable pageable) {
		if (dni == null || dni.isBlank()) {
			return clienteRepository.findAll(pageable);
		}
		return clienteRepository.findByDniContainingIgnoreCase(dni.trim(), pageable);
	}

	@Override
	public Page<Cliente> buscarPorNombreOApellido(String texto, Pageable pageable) {
		if (texto == null || texto.isBlank()) {
			return clienteRepository.findAll(pageable);
		}
		String filtro = texto.trim();
		return clienteRepository.findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(
				filtro, filtro, pageable);
	}

	@Override
	@Transactional
	public void deleteById(Long id) {
		if (!clienteRepository.existsById(id)) {
			throw new ReglaNegocioException("No se encontró el cliente con ID: " + id);
		}
		clienteRepository.deleteById(id);
	}

	private void validarUnicidad(Cliente cliente) {
		Long id = cliente.getId();
		boolean dniDuplicado = (id == null)
				? clienteRepository.existsByDni(cliente.getDni())
				: clienteRepository.existsByDniAndIdNot(cliente.getDni(), id);
		if (dniDuplicado) {
			throw new ReglaNegocioException("Ya existe un cliente registrado con el DNI: " + cliente.getDni());
		}

		boolean emailDuplicado = (id == null)
				? clienteRepository.existsByEmail(cliente.getEmail())
				: clienteRepository.existsByEmailAndIdNot(cliente.getEmail(), id);
		if (emailDuplicado) {
			throw new ReglaNegocioException("Ya existe un cliente registrado con el email: " + cliente.getEmail());
		}
	}
}

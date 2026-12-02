package com.gestorturnos.app.repositories;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.gestorturnos.app.entities.Cliente;

@Repository
public interface IClienteRepository extends JpaRepository<Cliente, Long> {

	Optional<Cliente> findByEmail(String email);

	boolean existsByEmail(String email);

	boolean existsByEmailAndIdNot(String email, Long id);

	Optional<Cliente> findByDni(String dni);

	boolean existsByDni(String dni);

	boolean existsByDniAndIdNot(String dni, Long id);

	Page<Cliente> findByDniContainingIgnoreCase(String dni, Pageable pageable);

	Page<Cliente> findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(String nombre, String apellido,
			Pageable pageable);
}

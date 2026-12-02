package com.gestorturnos.app.services;

/**
 * Excepción de dominio para validaciones y reglas de negocio en la capa de servicios.
 * Al heredar de RuntimeException, dispara el rollback automático en métodos @Transactional.
 */
public class ReglaNegocioException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public ReglaNegocioException(String message) {
		super(message);
	}

	public ReglaNegocioException(String message, Throwable cause) {
		super(message, cause);
	}
}

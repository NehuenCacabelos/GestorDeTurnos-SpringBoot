package com.gestorturnos.app.entities;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "profesionales")
public class Profesional implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotEmpty(message = "El nombre es obligatorio")
	@Size(max = 80, message = "El nombre no puede superar los 80 caracteres")
	@Column(nullable = false, length = 80)
	private String nombre;

	@NotEmpty(message = "El apellido es obligatorio")
	@Size(max = 80, message = "El apellido no puede superar los 80 caracteres")
	@Column(nullable = false, length = 80)
	private String apellido;

	@NotEmpty(message = "La matrícula es obligatoria")
	@Size(max = 40, message = "La matrícula no puede superar los 40 caracteres")
	@Column(nullable = false, unique = true, length = 40)
	private String matricula;

	@NotNull(message = "La especialidad es obligatoria")
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "especialidad_id", nullable = false)
	private Especialidad especialidad;

	public Profesional() {
	}

	public Profesional(Long id, String nombre, String apellido, String matricula, Especialidad especialidad) {
		this.id = id;
		this.nombre = nombre;
		this.apellido = apellido;
		this.matricula = matricula;
		this.especialidad = especialidad;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getApellido() {
		return apellido;
	}

	public void setApellido(String apellido) {
		this.apellido = apellido;
	}

	public String getMatricula() {
		return matricula;
	}

	public void setMatricula(String matricula) {
		this.matricula = matricula;
	}

	public Especialidad getEspecialidad() {
		return especialidad;
	}

	public void setEspecialidad(Especialidad especialidad) {
		this.especialidad = especialidad;
	}
}

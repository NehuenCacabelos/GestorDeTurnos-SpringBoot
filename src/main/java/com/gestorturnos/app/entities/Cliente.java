package com.gestorturnos.app.entities;

import java.io.Serializable;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "clientes")
public class Cliente implements Serializable {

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

	@NotEmpty(message = "El DNI es obligatorio")
	@Size(max = 20, message = "El DNI no puede superar los 20 caracteres")
	@Column(nullable = false, unique = true, length = 20)
	private String dni;

	@NotEmpty(message = "El email es obligatorio")
	@Email(message = "Debe ingresar un email válido")
	@Size(max = 120, message = "El email no puede superar los 120 caracteres")
	@Column(nullable = false, unique = true, length = 120)
	private String email;

	@NotEmpty(message = "El teléfono es obligatorio")
	@Size(max = 30, message = "El teléfono no puede superar los 30 caracteres")
	@Column(nullable = false, length = 30)
	private String telefono;

	@Column(length = 255)
	private String foto;

	@Column(name = "create_at", nullable = false, updatable = false)
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private LocalDate createAt;

	public Cliente() {
	}

	public Cliente(Long id, String nombre, String apellido, String dni, String email, String telefono, String foto,
			LocalDate createAt) {
		this.id = id;
		this.nombre = nombre;
		this.apellido = apellido;
		this.dni = dni;
		this.email = email;
		this.telefono = telefono;
		this.foto = foto;
		this.createAt = createAt;
	}

	@PrePersist
	public void prePersist() {
		if (this.createAt == null) {
			this.createAt = LocalDate.now();
		}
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

	public String getDni() {
		return dni;
	}

	public void setDni(String dni) {
		this.dni = dni;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getTelefono() {
		return telefono;
	}

	public void setTelefono(String telefono) {
		this.telefono = telefono;
	}

	public String getFoto() {
		return foto;
	}

	public void setFoto(String foto) {
		this.foto = foto;
	}

	public LocalDate getCreateAt() {
		return createAt;
	}

	public void setCreateAt(LocalDate createAt) {
		this.createAt = createAt;
	}
}

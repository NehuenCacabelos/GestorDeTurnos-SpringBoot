package com.gestorturnos.app.entities;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "turnos")
public class Turno implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotNull(message = "La fecha del turno es obligatoria")
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@Column(nullable = false)
	private LocalDate fecha;

	@NotNull(message = "La hora del turno es obligatoria")
	@DateTimeFormat(pattern = "HH:mm")
	@Column(nullable = false)
	private LocalTime hora;

	@Size(max = 500, message = "Las observaciones no pueden superar los 500 caracteres")
	@Column(length = 500)
	private String observaciones;

	@NotNull(message = "El estado del turno es obligatorio")
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private EstadoTurno estado = EstadoTurno.PENDIENTE;

	@NotNull(message = "El cliente es obligatorio")
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "cliente_id", nullable = false)
	private Cliente cliente;

	@NotNull(message = "El profesional es obligatorio")
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "profesional_id", nullable = false)
	private Profesional profesional;

	public Turno() {
	}

	public Turno(Long id, LocalDate fecha, LocalTime hora, String observaciones, EstadoTurno estado, Cliente cliente,
			Profesional profesional) {
		this.id = id;
		this.fecha = fecha;
		this.hora = hora;
		this.observaciones = observaciones;
		this.estado = estado != null ? estado : EstadoTurno.PENDIENTE;
		this.cliente = cliente;
		this.profesional = profesional;
	}

	@PrePersist
	public void prePersist() {
		if (this.estado == null) {
			this.estado = EstadoTurno.PENDIENTE;
		}
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public void setFecha(LocalDate fecha) {
		this.fecha = fecha;
	}

	public LocalTime getHora() {
		return hora;
	}

	public void setHora(LocalTime hora) {
		this.hora = hora;
	}

	public String getObservaciones() {
		return observaciones;
	}

	public void setObservaciones(String observaciones) {
		this.observaciones = observaciones;
	}

	public EstadoTurno getEstado() {
		return estado;
	}

	public void setEstado(EstadoTurno estado) {
		this.estado = estado;
	}

	public Cliente getCliente() {
		return cliente;
	}

	public void setCliente(Cliente cliente) {
		this.cliente = cliente;
	}

	public Profesional getProfesional() {
		return profesional;
	}

	public void setProfesional(Profesional profesional) {
		this.profesional = profesional;
	}
}

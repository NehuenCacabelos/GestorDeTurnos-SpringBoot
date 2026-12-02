package com.gestorturnos.app.controllers;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriComponentsBuilder;

import com.gestorturnos.app.entities.EstadoTurno;
import com.gestorturnos.app.entities.Turno;
import com.gestorturnos.app.services.IClienteService;
import com.gestorturnos.app.services.IProfesionalService;
import com.gestorturnos.app.services.ITurnoService;
import com.gestorturnos.app.services.ReglaNegocioException;

import jakarta.validation.Valid;

/**
 * Controlador MVC para la agenda y gestión de turnos.
 */
@Controller
@RequestMapping("/turnos")
public class TurnoController {

	private static final int PAGE_SIZE = 8;

	private final ITurnoService turnoService;
	private final IClienteService clienteService;
	private final IProfesionalService profesionalService;

	public TurnoController(ITurnoService turnoService, IClienteService clienteService,
			IProfesionalService profesionalService) {
		this.turnoService = turnoService;
		this.clienteService = clienteService;
		this.profesionalService = profesionalService;
	}

	@GetMapping
	public String listar(
			@RequestParam(required = false) EstadoTurno estado,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
			@RequestParam(required = false) Long profesionalId,
			@RequestParam(required = false) Long clienteId,
			@RequestParam(defaultValue = "0") int page,
			Model model) {
		Pageable pageable = PageRequest.of(
				Math.max(page, 0),
				PAGE_SIZE,
				Sort.by(Sort.Order.desc("fecha"), Sort.Order.asc("hora")));

		Page<Turno> turnos;
		UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromPath("/turnos");

		if (estado != null) {
			turnos = turnoService.findByEstado(estado, pageable);
			uriBuilder.queryParam("estado", estado);
		} else if (fecha != null) {
			turnos = turnoService.findByFecha(fecha, pageable);
			uriBuilder.queryParam("fecha", fecha);
		} else if (profesionalId != null) {
			turnos = turnoService.findByProfesionalId(profesionalId, pageable);
			uriBuilder.queryParam("profesionalId", profesionalId);
		} else if (clienteId != null) {
			turnos = turnoService.findByClienteId(clienteId, pageable);
			uriBuilder.queryParam("clienteId", clienteId);
		} else {
			turnos = turnoService.findAll(pageable);
		}

		model.addAttribute("turnos", turnos);
		model.addAttribute("estado", estado);
		model.addAttribute("fecha", fecha);
		model.addAttribute("profesionalId", profesionalId);
		model.addAttribute("clienteId", clienteId);
		model.addAttribute("estados", EstadoTurno.values());
		model.addAttribute("profesionales", profesionalService.findAll());
		model.addAttribute("clientes", clienteService.findAll());
		model.addAttribute("baseUrl", uriBuilder.encode().toUriString());
		return "turnos/listar";
	}

	@GetMapping("/nuevo")
	public String crear(Model model) {
		model.addAttribute("turno", new Turno());
		cargarFormulario(model, "Nuevo Turno");
		return "turnos/form";
	}

	@GetMapping("/editar/{id}")
	public String editar(@PathVariable Long id, Model model, RedirectAttributes flash) {
		Turno turno = turnoService.findById(id).orElse(null);
		if (turno == null) {
			flash.addFlashAttribute("error", "El turno solicitado no existe.");
			return "redirect:/turnos";
		}
		model.addAttribute("turno", turno);
		cargarFormulario(model, "Editar Turno");
		return "turnos/form";
	}

	@PostMapping("/guardar")
	public String guardar(@Valid @ModelAttribute("turno") Turno turno,
			BindingResult result, Model model, RedirectAttributes flash) {
		String titulo = (turno.getId() == null) ? "Nuevo Turno" : "Editar Turno";
		if (result.hasErrors()) {
			cargarFormulario(model, titulo);
			return "turnos/form";
		}
		try {
			boolean esNuevo = (turno.getId() == null);
			turnoService.save(turno);
			flash.addFlashAttribute("success",
					esNuevo ? "Turno asignado correctamente." : "Turno actualizado correctamente.");
			return "redirect:/turnos";
		} catch (ReglaNegocioException ex) {
			cargarFormulario(model, titulo);
			model.addAttribute("error", ex.getMessage());
			return "turnos/form";
		}
	}

	@PostMapping("/{id}/estado")
	public String cambiarEstado(@PathVariable Long id, @RequestParam EstadoTurno estado, RedirectAttributes flash) {
		try {
			turnoService.cambiarEstado(id, estado);
			flash.addFlashAttribute("success", "Estado del turno actualizado a " + estado + ".");
		} catch (ReglaNegocioException ex) {
			flash.addFlashAttribute("error", ex.getMessage());
		}
		return "redirect:/turnos";
	}

	@PostMapping("/eliminar/{id}")
	public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
		try {
			turnoService.deleteById(id);
			flash.addFlashAttribute("success", "Turno eliminado correctamente.");
		} catch (ReglaNegocioException ex) {
			flash.addFlashAttribute("error", ex.getMessage());
		}
		return "redirect:/turnos";
	}

	private void cargarFormulario(Model model, String titulo) {
		model.addAttribute("titulo", titulo);
		model.addAttribute("clientes", clienteService.findAll());
		model.addAttribute("profesionales", profesionalService.findAll());
		model.addAttribute("estados", EstadoTurno.values());
	}
}

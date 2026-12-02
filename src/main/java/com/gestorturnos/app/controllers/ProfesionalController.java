package com.gestorturnos.app.controllers;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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

import com.gestorturnos.app.entities.Profesional;
import com.gestorturnos.app.services.IEspecialidadService;
import com.gestorturnos.app.services.IProfesionalService;
import com.gestorturnos.app.services.ReglaNegocioException;

import jakarta.validation.Valid;

/**
 * Controlador MVC para la gestión de profesionales y su especialidad asociada.
 */
@Controller
@RequestMapping("/profesionales")
public class ProfesionalController {

	private static final int PAGE_SIZE = 8;

	private final IProfesionalService profesionalService;
	private final IEspecialidadService especialidadService;

	public ProfesionalController(IProfesionalService profesionalService, IEspecialidadService especialidadService) {
		this.profesionalService = profesionalService;
		this.especialidadService = especialidadService;
	}

	@GetMapping
	public String listar(@RequestParam(defaultValue = "0") int page, Model model) {
		Page<Profesional> profesionales = profesionalService
				.findAll(PageRequest.of(Math.max(page, 0), PAGE_SIZE, Sort.by("apellido", "nombre").ascending()));
		model.addAttribute("profesionales", profesionales);
		model.addAttribute("baseUrl", "/profesionales");
		return "profesionales/listar";
	}

	@GetMapping("/nuevo")
	public String crear(Model model) {
		model.addAttribute("profesional", new Profesional());
		cargarFormulario(model, "Nuevo Profesional");
		return "profesionales/form";
	}

	@GetMapping("/editar/{id}")
	public String editar(@PathVariable Long id, Model model, RedirectAttributes flash) {
		Profesional profesional = profesionalService.findById(id).orElse(null);
		if (profesional == null) {
			flash.addFlashAttribute("error", "El profesional solicitado no existe.");
			return "redirect:/profesionales";
		}
		model.addAttribute("profesional", profesional);
		cargarFormulario(model, "Editar Profesional");
		return "profesionales/form";
	}

	@PostMapping("/guardar")
	public String guardar(@Valid @ModelAttribute("profesional") Profesional profesional,
			BindingResult result, Model model, RedirectAttributes flash) {
		String titulo = (profesional.getId() == null) ? "Nuevo Profesional" : "Editar Profesional";
		if (result.hasErrors()) {
			cargarFormulario(model, titulo);
			return "profesionales/form";
		}
		try {
			boolean esNuevo = (profesional.getId() == null);
			profesionalService.save(profesional);
			flash.addFlashAttribute("success",
					esNuevo ? "Profesional registrado correctamente." : "Profesional actualizado correctamente.");
			return "redirect:/profesionales";
		} catch (ReglaNegocioException ex) {
			cargarFormulario(model, titulo);
			model.addAttribute("error", ex.getMessage());
			return "profesionales/form";
		}
	}

	@PostMapping("/eliminar/{id}")
	public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
		try {
			profesionalService.deleteById(id);
			flash.addFlashAttribute("success", "Profesional eliminado correctamente.");
		} catch (ReglaNegocioException ex) {
			flash.addFlashAttribute("error", ex.getMessage());
		} catch (DataIntegrityViolationException ex) {
			flash.addFlashAttribute("error",
					"No se puede eliminar el profesional porque tiene turnos registrados.");
		}
		return "redirect:/profesionales";
	}

	private void cargarFormulario(Model model, String titulo) {
		model.addAttribute("titulo", titulo);
		model.addAttribute("especialidades", especialidadService.findAll());
	}
}

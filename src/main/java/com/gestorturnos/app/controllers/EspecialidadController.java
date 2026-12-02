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

import com.gestorturnos.app.entities.Especialidad;
import com.gestorturnos.app.services.IEspecialidadService;
import com.gestorturnos.app.services.ReglaNegocioException;

import jakarta.validation.Valid;

/**
 * Controlador MVC para la gestión de especialidades.
 */
@Controller
@RequestMapping("/especialidades")
public class EspecialidadController {

	private static final int PAGE_SIZE = 8;

	private final IEspecialidadService especialidadService;

	public EspecialidadController(IEspecialidadService especialidadService) {
		this.especialidadService = especialidadService;
	}

	@GetMapping
	public String listar(@RequestParam(defaultValue = "0") int page, Model model) {
		Page<Especialidad> especialidades = especialidadService
				.findAll(PageRequest.of(Math.max(page, 0), PAGE_SIZE, Sort.by("nombre").ascending()));
		model.addAttribute("especialidades", especialidades);
		model.addAttribute("baseUrl", "/especialidades");
		return "especialidades/listar";
	}

	@GetMapping("/nuevo")
	public String crear(Model model) {
		model.addAttribute("especialidad", new Especialidad());
		model.addAttribute("titulo", "Nueva Especialidad");
		return "especialidades/form";
	}

	@GetMapping("/editar/{id}")
	public String editar(@PathVariable Long id, Model model, RedirectAttributes flash) {
		Especialidad especialidad = especialidadService.findById(id).orElse(null);
		if (especialidad == null) {
			flash.addFlashAttribute("error", "La especialidad solicitada no existe.");
			return "redirect:/especialidades";
		}
		model.addAttribute("especialidad", especialidad);
		model.addAttribute("titulo", "Editar Especialidad");
		return "especialidades/form";
	}

	@PostMapping("/guardar")
	public String guardar(@Valid @ModelAttribute("especialidad") Especialidad especialidad,
			BindingResult result, Model model, RedirectAttributes flash) {
		String titulo = (especialidad.getId() == null) ? "Nueva Especialidad" : "Editar Especialidad";
		if (result.hasErrors()) {
			model.addAttribute("titulo", titulo);
			return "especialidades/form";
		}
		try {
			boolean esNueva = (especialidad.getId() == null);
			especialidadService.save(especialidad);
			flash.addFlashAttribute("success",
					esNueva ? "Especialidad creada correctamente." : "Especialidad actualizada correctamente.");
			return "redirect:/especialidades";
		} catch (ReglaNegocioException ex) {
			model.addAttribute("titulo", titulo);
			model.addAttribute("error", ex.getMessage());
			return "especialidades/form";
		}
	}

	@PostMapping("/eliminar/{id}")
	public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
		try {
			especialidadService.deleteById(id);
			flash.addFlashAttribute("success", "Especialidad eliminada correctamente.");
		} catch (ReglaNegocioException ex) {
			flash.addFlashAttribute("error", ex.getMessage());
		} catch (DataIntegrityViolationException ex) {
			flash.addFlashAttribute("error",
					"No se puede eliminar la especialidad porque tiene profesionales asociados.");
		}
		return "redirect:/especialidades";
	}
}

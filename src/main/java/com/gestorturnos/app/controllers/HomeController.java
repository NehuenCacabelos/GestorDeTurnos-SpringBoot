package com.gestorturnos.app.controllers;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.gestorturnos.app.entities.EstadoTurno;
import com.gestorturnos.app.services.IClienteService;
import com.gestorturnos.app.services.IEspecialidadService;
import com.gestorturnos.app.services.IProfesionalService;
import com.gestorturnos.app.services.ITurnoService;

/**
 * Controlador principal que renderiza el panel de inicio del consultorio.
 */
@Controller
public class HomeController {

	private final ITurnoService turnoService;
	private final IClienteService clienteService;
	private final IProfesionalService profesionalService;
	private final IEspecialidadService especialidadService;

	public HomeController(ITurnoService turnoService, IClienteService clienteService,
			IProfesionalService profesionalService, IEspecialidadService especialidadService) {
		this.turnoService = turnoService;
		this.clienteService = clienteService;
		this.profesionalService = profesionalService;
		this.especialidadService = especialidadService;
	}

	@GetMapping("/")
	public String index(Model model) {
		PageRequest single = PageRequest.of(0, 1);
		model.addAttribute("totalTurnosPendientes",
				turnoService.findByEstado(EstadoTurno.PENDIENTE, single).getTotalElements());
		model.addAttribute("totalClientes", clienteService.findAll(single).getTotalElements());
		model.addAttribute("totalProfesionales", profesionalService.findAll(single).getTotalElements());
		model.addAttribute("totalEspecialidades", especialidadService.findAll(single).getTotalElements());
		return "index";
	}
}

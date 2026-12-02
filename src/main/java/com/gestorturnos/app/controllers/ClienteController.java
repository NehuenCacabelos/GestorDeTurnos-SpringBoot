package com.gestorturnos.app.controllers;

import java.io.IOException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriComponentsBuilder;

import com.gestorturnos.app.entities.Cliente;
import com.gestorturnos.app.entities.Turno;
import com.gestorturnos.app.services.IClienteService;
import com.gestorturnos.app.services.ITurnoService;
import com.gestorturnos.app.services.IUploadFileService;
import com.gestorturnos.app.services.ReglaNegocioException;

import jakarta.validation.Valid;

/**
 * Controlador MVC para la gestión de clientes, búsqueda por DNI/nombre y carga de fotos.
 */
@Controller
@RequestMapping("/clientes")
public class ClienteController {

	private static final int PAGE_SIZE = 8;

	private final IClienteService clienteService;
	private final IUploadFileService uploadFileService;
	private final ITurnoService turnoService;

	public ClienteController(IClienteService clienteService, IUploadFileService uploadFileService,
			ITurnoService turnoService) {
		this.clienteService = clienteService;
		this.uploadFileService = uploadFileService;
		this.turnoService = turnoService;
	}

	@GetMapping
	public String listar(
			@RequestParam(defaultValue = "dni") String criterio,
			@RequestParam(required = false) String q,
			@RequestParam(defaultValue = "0") int page,
			Model model) {
		Pageable pageable = PageRequest.of(Math.max(page, 0), PAGE_SIZE, Sort.by("apellido", "nombre").ascending());
		String filtro = (q != null) ? q.trim() : "";

		Page<Cliente> clientes;
		UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromPath("/clientes");
		if (!filtro.isEmpty()) {
			clientes = "nombre".equals(criterio)
					? clienteService.buscarPorNombreOApellido(filtro, pageable)
					: clienteService.buscarPorDni(filtro, pageable);
			uriBuilder.queryParam("criterio", criterio).queryParam("q", filtro);
		} else {
			clientes = clienteService.findAll(pageable);
		}

		model.addAttribute("clientes", clientes);
		model.addAttribute("criterio", criterio);
		model.addAttribute("q", filtro);
		model.addAttribute("baseUrl", uriBuilder.encode().toUriString());
		return "clientes/listar";
	}

	@GetMapping("/ver/{id}")
	public String ver(@PathVariable Long id, @RequestParam(defaultValue = "0") int page, Model model,
			RedirectAttributes flash) {
		Cliente cliente = clienteService.findById(id).orElse(null);
		if (cliente == null) {
			flash.addFlashAttribute("error", "El cliente solicitado no existe.");
			return "redirect:/clientes";
		}
		Page<Turno> turnos = turnoService.findByClienteId(id,
				PageRequest.of(Math.max(page, 0), 5, Sort.by("fecha", "hora").descending()));
		model.addAttribute("cliente", cliente);
		model.addAttribute("turnos", turnos);
		model.addAttribute("baseUrl", "/clientes/ver/" + id);
		return "clientes/detalle";
	}

	@GetMapping("/nuevo")
	public String crear(Model model) {
		model.addAttribute("cliente", new Cliente());
		model.addAttribute("titulo", "Nuevo Cliente");
		return "clientes/form";
	}

	@GetMapping("/editar/{id}")
	public String editar(@PathVariable Long id, Model model, RedirectAttributes flash) {
		Cliente cliente = clienteService.findById(id).orElse(null);
		if (cliente == null) {
			flash.addFlashAttribute("error", "El cliente solicitado no existe.");
			return "redirect:/clientes";
		}
		model.addAttribute("cliente", cliente);
		model.addAttribute("titulo", "Editar Cliente");
		return "clientes/form";
	}

	@PostMapping("/guardar")
	public String guardar(@Valid @ModelAttribute("cliente") Cliente cliente,
			BindingResult result,
			@RequestParam(value = "archivoFoto", required = false) MultipartFile archivoFoto,
			Model model,
			RedirectAttributes flash) {
		String titulo = (cliente.getId() == null) ? "Nuevo Cliente" : "Editar Cliente";
		String fotoAnterior = obtenerFotoActual(cliente.getId());

		if (result.hasErrors()) {
			if (cliente.getFoto() == null) {
				cliente.setFoto(fotoAnterior);
			}
			model.addAttribute("titulo", titulo);
			return "clientes/form";
		}

		String nuevaFoto = null;
		try {
			if (archivoFoto != null && !archivoFoto.isEmpty()) {
				nuevaFoto = uploadFileService.copy(archivoFoto);
				cliente.setFoto(nuevaFoto);
			} else if (fotoAnterior != null) {
				cliente.setFoto(fotoAnterior);
			}

			boolean esNuevo = (cliente.getId() == null);
			clienteService.save(cliente);

			if (nuevaFoto != null && fotoAnterior != null && !fotoAnterior.equals(nuevaFoto)) {
				uploadFileService.delete(fotoAnterior);
			}
			flash.addFlashAttribute("success",
					esNuevo ? "Cliente registrado correctamente." : "Cliente actualizado correctamente.");
			return "redirect:/clientes";
		} catch (ReglaNegocioException ex) {
			limpiarArchivoFallido(nuevaFoto, cliente, fotoAnterior);
			model.addAttribute("titulo", titulo);
			model.addAttribute("error", ex.getMessage());
			return "clientes/form";
		} catch (IOException ex) {
			limpiarArchivoFallido(nuevaFoto, cliente, fotoAnterior);
			model.addAttribute("titulo", titulo);
			model.addAttribute("error", "No se pudo guardar la imagen en el servidor.");
			return "clientes/form";
		}
	}

	@PostMapping("/eliminar/{id}")
	public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
		String foto = obtenerFotoActual(id);
		try {
			clienteService.deleteById(id);
			uploadFileService.delete(foto);
			flash.addFlashAttribute("success", "Cliente eliminado correctamente.");
		} catch (ReglaNegocioException ex) {
			flash.addFlashAttribute("error", ex.getMessage());
		} catch (DataIntegrityViolationException ex) {
			flash.addFlashAttribute("error",
					"No se puede eliminar el cliente porque tiene turnos asociados.");
		}
		return "redirect:/clientes";
	}

	private String obtenerFotoActual(Long clienteId) {
		if (clienteId == null) {
			return null;
		}
		return clienteService.findById(clienteId).map(Cliente::getFoto).orElse(null);
	}

	private void limpiarArchivoFallido(String nuevaFoto, Cliente cliente, String fotoAnterior) {
		if (nuevaFoto != null) {
			uploadFileService.delete(nuevaFoto);
		}
		cliente.setFoto(fotoAnterior);
	}
}

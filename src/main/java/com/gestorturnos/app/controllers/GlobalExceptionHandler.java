package com.gestorturnos.app.controllers;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Manejador global de excepciones web para presentar mensajes controlados al usuario.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(MaxUploadSizeExceededException.class)
	public String handleMaxUploadSize(MaxUploadSizeExceededException ex, RedirectAttributes flash) {
		flash.addFlashAttribute("error", "La imagen seleccionada supera el tamaño máximo permitido (5 MB).");
		return "redirect:/clientes";
	}
}

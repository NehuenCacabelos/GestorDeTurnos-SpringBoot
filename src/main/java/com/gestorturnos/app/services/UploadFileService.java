package com.gestorturnos.app.services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;

/**
 * Implementación de almacenamiento físico de imágenes en el servidor mediante MultipartFile.
 */
@Service
public class UploadFileService implements IUploadFileService {

	private static final Set<String> EXTENSIONES_PERMITIDAS = Set.of(".jpg", ".jpeg", ".png", ".webp");
	private static final Set<String> CONTENT_TYPES_PERMITIDOS = Set.of("image/jpeg", "image/png", "image/webp");

	private final Path rootLocation;

	public UploadFileService(@Value("${app.uploads.dir:uploads/clientes}") String uploadDir) {
		this.rootLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
	}

	@PostConstruct
	public void init() throws IOException {
		Files.createDirectories(rootLocation);
	}

	@Override
	public String copy(MultipartFile file) throws IOException {
		if (file == null || file.isEmpty()) {
			throw new ReglaNegocioException("Debe seleccionar un archivo de imagen válido.");
		}

		String originalFilename = file.getOriginalFilename();
		String cleanFilename = (originalFilename != null)
				? Paths.get(originalFilename).getFileName().toString().trim()
				: "";
		String extension = obtenerExtension(cleanFilename);
		String contentType = file.getContentType();

		if (!EXTENSIONES_PERMITIDAS.contains(extension)
				|| (contentType != null && !CONTENT_TYPES_PERMITIDOS.contains(contentType.toLowerCase()))) {
			throw new ReglaNegocioException("Formato de imagen no permitido. Use JPG, PNG o WEBP.");
		}

		Files.createDirectories(rootLocation);
		String uniqueFilename = UUID.randomUUID() + "_" + cleanFilename.replaceAll("\\s+", "_");
		Path targetPath = resolveSafePath(uniqueFilename);
		Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
		return uniqueFilename;
	}

	@Override
	public boolean delete(String filename) {
		if (filename == null || filename.isBlank()) {
			return false;
		}
		try {
			Path targetPath = resolveSafePath(filename);
			return Files.deleteIfExists(targetPath);
		} catch (IOException | ReglaNegocioException ex) {
			return false;
		}
	}

	@Override
	public Path load(String filename) {
		return resolveSafePath(filename);
	}

	private Path resolveSafePath(String filename) {
		Path resolved = rootLocation.resolve(filename).normalize();
		if (!resolved.startsWith(rootLocation)) {
			throw new ReglaNegocioException("Nombre de archivo inválido.");
		}
		return resolved;
	}

	private String obtenerExtension(String filename) {
		int lastDot = filename.lastIndexOf('.');
		if (lastDot < 0) {
			return "";
		}
		return filename.substring(lastDot).toLowerCase();
	}
}

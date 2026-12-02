package com.gestorturnos.app.services;

import java.io.IOException;
import java.nio.file.Path;

import org.springframework.web.multipart.MultipartFile;

/**
 * Contrato de servicio para almacenar, resolver y eliminar archivos subidos al servidor.
 */
public interface IUploadFileService {

	String copy(MultipartFile file) throws IOException;

	boolean delete(String filename);

	Path load(String filename);
}

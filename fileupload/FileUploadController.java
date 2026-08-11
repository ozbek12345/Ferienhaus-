package de.elbtalgenuss.fileupload;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Logger;

@Controller
@RequestMapping("/upload")
public class FileUploadController {

	private static final Logger logger = Logger.getLogger(FileUploadController.class.getName());
	private final FileUploadService fileUploadService;

	@Autowired
	public FileUploadController(FileUploadService fileUploadService) {
		this.fileUploadService = fileUploadService;
	}

	/**
	 * Displays the upload form with existing images.
	 */
	@GetMapping
	public String showUploadForm(Model model, @RequestParam(value = "owner", required = false) String owner) {
		List<Image> images = owner != null && !owner.isEmpty()
			? fileUploadService.getImagesByOwner(owner)
			: fileUploadService.getAllImages();

		model.addAttribute("files", images);
		return "upload";
	}

	/**
	 * Handles file upload and associates it with an owner.
	 */
	@PostMapping
	public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file,
										@RequestParam("owner") String owner) {
		try {
			Long imageId = fileUploadService.uploadFile(file, owner);
			String filePath = fileUploadService.getFilePath(imageId);
			logger.info("File uploaded successfully: " + filePath);
			return ResponseEntity.ok().body(Map.of("filePath", filePath));
		} catch (IOException e) {
			logger.severe("Failed to upload file: " + e.getMessage());
			return ResponseEntity.status(500).body(Map.of("error", "Failed to upload file"));
		} catch (IllegalArgumentException e) {
			logger.warning("Invalid file upload attempt: " + e.getMessage());
			return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
		}
	}

	/**
	 * Deletes an image by its ID.
	 */
	@DeleteMapping("/id/{id}")
	public ResponseEntity<String> deleteImageById(@PathVariable Long id) {
		if (fileUploadService.deleteImage(id)) {
			return ResponseEntity.ok("Image deleted successfully");
		} else {
			return ResponseEntity.status(404).body("Image not found");
		}
	}

	/**
	 * Deletes an image by its file name.
	 */
	@DeleteMapping("/fileName/{fileName}")
	public ResponseEntity<String> deleteImageByFileName(@PathVariable String fileName) {
		Optional<Image> image = fileUploadService.getImageByFileName(fileName);
		if (image.isPresent()) {
			boolean isDeleted = fileUploadService.deleteImage(image.get().getId());
			if (isDeleted) {
				return ResponseEntity.ok("Image deleted successfully");
			}
		}
		return ResponseEntity.status(404).body("Image not found");
	}

	/**
	 * Deletes all images associated with a specific owner.
	 */
	@DeleteMapping("/owner/{owner}")
	public ResponseEntity<String> deleteImagesByOwner(@PathVariable String owner) {
		fileUploadService.deleteImagesByOwner(owner);
		return ResponseEntity.ok("All images for owner " + owner + " deleted successfully");
	}
}

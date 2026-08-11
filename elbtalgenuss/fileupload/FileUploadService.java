package de.elbtalgenuss.fileupload;

import org.salespointframework.files.FileStorage;
import org.salespointframework.files.NamedBinary;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

@Service
public class FileUploadService {

	private final Path uploadDirPath;
	private final FileStorage fileStorage;
	private final ImageRepository imageRepository;

	private static final Logger logger = Logger.getLogger(FileUploadService.class.getName());

	@Autowired
	public FileUploadService(FileStorage fileStorage, @Value("${file.uploadDir}") String uploadDir, ImageRepository imageRepository) {
		this.fileStorage = fileStorage;
		this.uploadDirPath = Paths.get(uploadDir).toAbsolutePath().normalize(); // Normalize the upload directory path
		this.imageRepository = imageRepository;

		// Ensure the upload directory exists
		try {
			Files.createDirectories(this.uploadDirPath);
		} catch (IOException e) {
			throw new IllegalStateException("Could not create upload directory: " + this.uploadDirPath, e);
		}
	}

	/**
	 * Uploads a file and associates it with an owner.
	 *
	 * @param file  The file to upload
	 * @param owner The owner of the file
	 * @return The ID of the saved image
	 * @throws IOException If an error occurs during file upload
	 */
	public Long uploadFile(MultipartFile file, String owner) throws IOException {
		logger.info("Starting file upload: " + file.getOriginalFilename());
		validateFile(file);

		Path filePath = uploadDirPath.resolve(file.getOriginalFilename());
		Files.write(filePath, file.getBytes());
		logger.info("File written to: " + filePath);

		Image image = new Image();
		image.setFileName(file.getOriginalFilename());
		image.setOwner(owner);
		Image savedImage = imageRepository.save(image);
		logger.info("Image saved in database with ID: " + savedImage.getId());

		return savedImage.getId();
	}

	/**
	 * Gets the file path for an image by its ID.
	 *
	 * @param imageId The ID of the image
	 * @return The relative file path, or null if the image does not exist
	 */
	public String getFilePath(Long imageId) {
		return imageRepository.findById(imageId)
			.map(image -> "/uploads/" + image.getFileName())
			.orElse(null);
	}

	/**
	 * Retrieves all images owned by a specific owner.
	 *
	 * @param owner The owner's identifier
	 * @return A list of images belonging to the owner
	 */
	public List<Image> getImagesByOwner(String owner) {
		return imageRepository.findByOwner(owner);
	}

	/**
	 * Retrieves all images in the repository.
	 *
	 * @return A list of all images
	 */
	public List<Image> getAllImages() {
		return imageRepository.findAll();
	}

	/**
	 * Deletes an image by its ID, both from the filesystem and the database.
	 *
	 * @param id The ID of the image to delete
	 * @return True if the image was successfully deleted, false otherwise
	 */
	public boolean deleteImage(Long id) {
		return imageRepository.findById(id).map(image -> {
			try {
				Files.deleteIfExists(uploadDirPath.resolve(image.getFileName())); // Delete from filesystem
				imageRepository.delete(image); // Delete from database
				return true;
			} catch (IOException e) {
				logger.severe("Failed to delete file: " + e.getMessage());
				return false;
			}
		}).orElse(false);
	}

	/**
	 * Deletes all images owned by a specific owner.
	 *
	 * @param owner The owner's identifier
	 */
	public void deleteImagesByOwner(String owner) {
		List<Image> images = imageRepository.findByOwner(owner);
		for (Image image : images) {
			try {
				Files.deleteIfExists(uploadDirPath.resolve(image.getFileName()));
			} catch (IOException e) {
				logger.severe("Failed to delete file: " + e.getMessage());
			}
		}
		imageRepository.deleteAll(images);
	}

	/**
	 * Validates that the uploaded file is not empty and has an acceptable content type.
	 *
	 * @param file The file to validate
	 */
	private void validateFile(MultipartFile file) {
		if (file.isEmpty()) {
			throw new IllegalArgumentException("File is empty");
		}
		if (!isValidFileType(file.getContentType())) {
			throw new IllegalArgumentException("Invalid file type: " + file.getContentType());
		}
	}

	/**
	 * Checks if the content type is valid for image uploads.
	 *
	 * @param contentType The content type of the file
	 * @return True if the content type is valid, false otherwise
	 */
	private boolean isValidFileType(String contentType) {
		return contentType != null && contentType.startsWith("image/");
	}

	public Optional<Image> getImageByFileName(String fileName) {
		return imageRepository.findByFileName(fileName);
	}

}

package de.elbtalgenuss.fileupload;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ImageRepository extends JpaRepository<Image, Long> {
    List<Image> findByOwner(String owner);

	Optional<Image> findByFileName(String fileName);
}
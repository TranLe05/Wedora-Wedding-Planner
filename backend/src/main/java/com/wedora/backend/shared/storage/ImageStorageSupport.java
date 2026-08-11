package com.wedora.backend.shared.storage;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.Locale;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class ImageStorageSupport {
    private static final long MAXIMUM_IMAGE_SIZE = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_FORMATS = Set.of("jpeg", "jpg", "png", "gif");
    private final CloudinaryImageService cloudinaryImageService;

    public void validateImage(MultipartFile image) {
        if (image == null || image.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Hãy chọn đúng file ảnh nhé");
        }

        if (image.getSize() > MAXIMUM_IMAGE_SIZE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dung lượng ảnh không được vượt quá 5MB nhé");
        }

        try (ImageInputStream input = ImageIO.createImageInputStream(image.getInputStream())) {
            if (input == null) {
                throw unsupportedImage();
            }

            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);

            if (!readers.hasNext()) {
                throw unsupportedImage();
            }

            ImageReader reader = readers.next();

            try {
                String format = reader.getFormatName().toLowerCase(Locale.ROOT);

                if (!ALLOWED_FORMATS.contains(format)) {
                    throw unsupportedImage();
                }
            } finally {
                reader.dispose();
            }
        } catch (IOException exception) {
            throw unsupportedImage();
        }
    }

    public void deleteImageSafely(String publicId) {
        if (publicId == null || publicId.isBlank()) return;

        try {
            cloudinaryImageService.delete(publicId);
        } catch (RuntimeException exception) {
            log.warn("Không thể xóa ảnh Cloudinary có publicId={}", publicId, exception);
        }
    }

    public void deleteOldImageSafely(String oldPublicId, String newPublicId) {
        if (oldPublicId == null || oldPublicId.isBlank() || oldPublicId.equals(newPublicId)) return;

        deleteImageSafely(oldPublicId);
    }

    private ResponseStatusException unsupportedImage() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "Chỉ hỗ trợ ảnh JPEG, JPG, PNG hoặc GIF");
    }
}

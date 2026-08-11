package com.wedora.backend.shared.storage;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.wedora.backend.shared.exception.ImageStorageException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CloudinaryImageService {
    private final Cloudinary cloudinary;

    public ImageUploadResult upload(MultipartFile file, String folder) {
        String generatedPublicId = UUID.randomUUID().toString();

        try {
            Map<?, ?> result = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", folder,
                            "public_id", generatedPublicId,
                            "resource_type", "image",
                            "overwrite", false
                    )
            );

            return new ImageUploadResult(
                    result.get("secure_url").toString(),
                    result.get("public_id").toString()
            );
        } catch (IOException exception) {
            throw new ImageStorageException("Không thể tải ảnh lên Cloudinary", exception);
        }
    }

    public void delete(String publicId) {
        if (publicId == null || publicId.isBlank()) return;

        try {
            cloudinary.uploader().destroy(
                    publicId,
                    ObjectUtils.asMap("resource_type", "image", "invalidate", true)
            );
        } catch (IOException exception) {
            throw new ImageStorageException("Không thể xóa ảnh khỏi Cloudinary", exception);
        }
    }
}

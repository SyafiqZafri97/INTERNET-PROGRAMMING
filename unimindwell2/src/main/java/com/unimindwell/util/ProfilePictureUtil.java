package com.unimindwell.util;

import jakarta.servlet.ServletContext;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

public class ProfilePictureUtil {

    public static String saveProfilePicture(MultipartFile file, ServletContext servletContext) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }

        String originalFilename = file.getOriginalFilename();
        String filename = UUID.randomUUID().toString();
        String extension = "";

        if (originalFilename != null) {
            int idx = originalFilename.lastIndexOf('.');
            if (idx > 0) {
                extension = originalFilename.substring(idx);
            }
        }

        String finalFilename = filename + extension;
        String relativeDir = "/resources/images/profiles";
        String absoluteDir = servletContext.getRealPath(relativeDir);

        if (absoluteDir == null) {
            throw new IOException("Unable to resolve upload directory");
        }

        Path uploadPath = Path.of(absoluteDir);
        Files.createDirectories(uploadPath);
        Path destination = uploadPath.resolve(finalFilename);
        file.transferTo(destination.toFile());

        return finalFilename;
    }
}

package org.com.recipes.core.domain.service;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.NoArgsConstructor;
import lombok.extern.java.Log;
import org.com.recipes.core.exception.impl.InvalidArgumentException;
import org.com.recipes.user.entity.id.UserId;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

@ApplicationScoped
@NoArgsConstructor
@Log
public class ImageService {

    private static final byte[] JPEG = new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] PNG = new byte[] {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'};
    private static final List<String> EXTENSIONS = List.of(".png", ".jpeg");

    private Path directory;

    @PostConstruct
    public void init() {
        Properties properties = new Properties();
        try (var input = ImageService.class.getResourceAsStream("/application.properties")) {
            if (input == null) {
                throw new IllegalStateException("application.properties not found");
            }
            properties.load(input);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read application.properties", e);
        }
        String configuredPath = properties.getProperty("avatars.directory");
        if (configuredPath == null || configuredPath.isBlank()) {
            throw new IllegalStateException("avatars.directory property is empty");
        }

        directory = Path.of(configuredPath).toAbsolutePath().normalize();

        try {
            Files.createDirectories(directory);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not create avatars directory " + directory, e);
        }
        log.info("Avatars directory: " + directory);
    }

    public void save(UserId id, byte[] image) {
        String extension = imageFormat(image);
        delete(id);
        try {
            Files.write(directory.resolve(id.getId() + extension), image);
            log.info("Avatar saved: " + id);
        }
        catch (IOException e) {
            throw new UncheckedIOException("Could not save avatar of user " + id, e);
        }
    }

    public void delete(UserId id) {
        try {
            for (String extension : EXTENSIONS) {
                Files.deleteIfExists(directory.resolve(id.getId() + extension));
            }
        }
        catch (IOException e) {
            throw new UncheckedIOException("Could not delete avatar of user " + id, e);
        }
    }

    public String mediaType(byte[] image) {
        return imageFormat(image).equals(".png") ? "image/png" : "image/jpeg";
    }

    private static String imageFormat(byte[] image) {
        if (checkSignature(image, JPEG)) {
            return ".jpeg";
        }
        else if (checkSignature(image, PNG)) {
            return ".png";
        }
        else {
            throw new InvalidArgumentException("Invalid image format, only PNG and JPEG are supported");
        }
    }

    private static boolean checkSignature(byte[] image, byte[] signature) {
        return image != null && image.length >= signature.length
                && Arrays.equals(image, 0, signature.length, signature, 0, signature.length);
    }
}

package course;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.UUID;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.MemoryCacheImageInputStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
class ActivityImages {
    private static final long MAX_PIXELS = 24_000_000L;

    private final Path directory;

    ActivityImages(@Value("${course.upload-directory}") Path directory) {
        this.directory = directory.toAbsolutePath().normalize();
    }

    boolean isJpeg(MultipartFile file) {
        if (file.isEmpty()) {
            return false;
        }
        Iterator<ImageReader> readers = ImageIO.getImageReadersByFormatName("JPEG");
        ImageReader reader = readers.next();
        try (InputStream input = file.getInputStream();
             ImageInputStream image = new MemoryCacheImageInputStream(input)) {
            reader.setInput(image, true, true);
            long pixels = (long) reader.getWidth(0) * reader.getHeight(0);
            return pixels <= MAX_PIXELS && reader.read(0) != null;
        } catch (IOException | IllegalArgumentException invalidImage) {
            return false;
        } finally {
            reader.dispose();
        }
    }

    String save(long userId, MultipartFile file) throws IOException {
        Path userDirectory = directory.resolve(Long.toString(userId));
        Files.createDirectories(userDirectory);
        String filename = UUID.randomUUID() + ".jpg";
        Path temporary = Files.createTempFile(userDirectory, "upload-", ".tmp");
        try {
            file.transferTo(temporary);
            Files.move(temporary, userDirectory.resolve(filename));
        } finally {
            Files.deleteIfExists(temporary);
        }
        return filename;
    }
}

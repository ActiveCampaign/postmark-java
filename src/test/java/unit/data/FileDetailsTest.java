package unit.data;

import base.BaseTest;
import com.postmarkapp.postmark.client.data.model.FileDetails;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * FileDetails tests, including MIME detection via tika-core.
 */
public class FileDetailsTest extends BaseTest {

    private String path(String name) {
        return getDefaultFilePath() + "/" + name;
    }

    @Test
    void detectsPdfContentType() throws IOException {
        assertEquals("application/pdf", FileDetails.getFileContentType(path("test.pdf")));
    }

    @Test
    void detectsJpegContentType() throws IOException {
        assertEquals("image/jpeg", FileDetails.getFileContentType(path("test.jpg")));
    }

    @Test
    void detectsTextContentType() throws IOException {
        assertEquals("text/plain", FileDetails.getFileContentType(path("test.txt")));
    }

    @Test
    void returnsFileNameWithoutDirectory() {
        assertEquals("test.pdf", FileDetails.getFileName(path("test.pdf")));
    }

    @Test
    void returnsFileContentBytes() throws IOException {
        assertArrayEquals(Files.readAllBytes(Paths.get(path("test.txt"))),
                FileDetails.getFileContent(path("test.txt")));
    }

    @Test
    void missingFileThrowsIoException() {
        assertThrows(NoSuchFileException.class, () -> FileDetails.getFileContent(path("missing.bin")));
        assertThrows(IOException.class, () -> FileDetails.getFileContentType(path("missing.bin")));
    }

    @Test
    void detectsContentFromBytesNotExtension() throws IOException {
        Path disguised = Files.createTempFile("disguised", ".txt");
        try {
            Files.copy(Paths.get(path("test.pdf")), disguised,
                    StandardCopyOption.REPLACE_EXISTING);
            assertEquals("application/pdf", FileDetails.getFileContentType(disguised.toString()));
        } finally {
            Files.deleteIfExists(disguised);
        }
    }
}

package com.resumematch;

import com.resumematch.service.DocumentService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

class DocumentServiceTest {
    private final DocumentService service = new DocumentService();

    @Test
    void roundTripDocx() throws Exception {
        byte[] bytes = service.export("Alex Example\nSKILLS\nJava");
        var file = new MockMultipartFile("file", "resume.docx", "application/octet-stream", bytes);
        assertEquals("Alex Example\nSKILLS\nJava\n", service.parse(file).get("text"));
    }

    @Test
    void rejectsUnsupportedExtension() {
        var file = new MockMultipartFile("file", "resume.exe", "application/octet-stream", new byte[]{1});
        assertThrows(ResponseStatusException.class, () -> service.parse(file));
    }

    @Test
    void rejectsBlankExport() {
        assertThrows(ResponseStatusException.class, () -> service.export(" "));
    }
}

package com.resumematch;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ResumeApiContractTest {
    private MockMvc mvc;

    @BeforeEach
    void setUp() throws Exception {
        var mapper = new ObjectMapper();
        mvc = MockMvcBuilders.standaloneSetup(new ResumeApi(mapper, new com.resumematch.service.DocumentService()), new ImprovementApi(mapper)).build();
    }

    @Test
    void rejectsBlankResume() throws Exception {
        mvc.perform(post("/api/scan").contentType("application/json")
                .content("{\"resume\":\"\",\"jd\":\"Java\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void extractsTextUpload() throws Exception {
        var file = new MockMultipartFile("file", "sample.txt", "text/plain",
                "Built Java APIs".getBytes(StandardCharsets.UTF_8));
        mvc.perform(multipart("/api/parse").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("Built Java APIs"));
    }

    @Test
    void exportsReadableDocx() throws Exception {
        byte[] bytes = mvc.perform(post("/api/export").contentType("application/json")
                .content("{\"text\":\"Alex Example\\nSKILLS\\nJava\"}"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=tailored_resume.docx"))
                .andReturn().getResponse().getContentAsByteArray();
        try (var doc = new XWPFDocument(new ByteArrayInputStream(bytes))) {
            assertEquals("Alex Example", doc.getParagraphs().getFirst().getText());
            assertEquals("Java", doc.getParagraphs().getLast().getText());
        }
    }

    @Test
    void flagsChangedClaims() throws Exception {
        mvc.perform(post("/api/improvements/audit").contentType("application/json")
                .content("{\"resume\":\"Built Java APIs\",\"draft\":\"Led 20 engineers\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reviewLines[0]").value("Led 20 engineers"));
    }

    @Test
    void rejectsUnapprovedRevision() throws Exception {
        mvc.perform(post("/api/improvements").contentType("application/json")
                .content("{\"label\":\"Sample\",\"resume\":\"Java\",\"jd\":\"Java\",\"draft\":\"Java\",\"approved\":false}"))
                .andExpect(status().isBadRequest());
    }
}

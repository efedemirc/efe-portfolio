package com.efedemirc.portfolio.cv;

import static org.assertj.core.api.Assertions.assertThat;

import com.efedemirc.portfolio.TestcontainersConfiguration;
import jakarta.persistence.EntityManager;
import java.io.IOException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class CvApiTest {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private EntityManager entityManager;

    @Test
    void downloadsThePublishedContentAsAPdfFile() throws IOException {
        var response = mvc.get().uri("/api/cv.pdf").exchange();

        assertThat(response).hasStatusOk();
        assertThat(response).hasContentType(MediaType.APPLICATION_PDF);
        assertThat(response.getResponse().getHeader(HttpHeaders.CONTENT_DISPOSITION))
                .isEqualTo("attachment; filename=\"Efe_Demir_Civelek_CV.pdf\"");
        assertThat(response.getResponse().getHeader(HttpHeaders.CACHE_CONTROL)).isEqualTo("no-cache");
        assertThat(text(response.getResponse().getContentAsByteArray())).contains(
                "Efe Demir Civelek", "University of Europe for Applied Sciences (UE), Potsdam, Germany | Sep 2023 - Sep 2026",
                "Turkish (Native), English (C1), German (A1)", "Software Engineering", "Solutiance AG", "Dysarthria Detection from Speech", "Spring Boot, Hibernate/JPA");
    }

    /** The renderer prints "#" for a character that the font does not have. Adapt this if the content needs a real "#". */
    @Test
    void theFontHasEveryPublishedCharacter() throws IOException {
        assertThat(text(mvc.get().uri("/api/cv.pdf").exchange().getResponse().getContentAsByteArray()))
                .doesNotContain("#");
    }

    @Test
    void doesNotPublishAnEmailAddress() throws IOException {
        assertThat(text(mvc.get().uri("/api/cv.pdf").exchange().getResponse().getContentAsByteArray()))
                .doesNotContain("@");
    }

    @Test
    void thePublishedContentFitsOnOnePage() throws IOException {
        byte[] pdf = mvc.get().uri("/api/cv.pdf").exchange().getResponse().getContentAsByteArray();

        try (var document = Loader.loadPDF(pdf)) {
            assertThat(document.getNumberOfPages()).isEqualTo(1);
        }
    }

    @Test
    void followsTheDatabase() throws IOException {
        mvc.get().uri("/api/cv.pdf").exchange(); // the first version is now kept in memory

        jdbc.update("UPDATE profile SET headline = 'A new headline'");
        entityManager.clear(); // the test runs in one transaction, where JPA would return the old object

        assertThat(text(mvc.get().uri("/api/cv.pdf").exchange().getResponse().getContentAsByteArray()))
                .contains("A new headline");
    }

    private static String text(byte[] pdf) throws IOException {
        try (var document = Loader.loadPDF(pdf)) {
            return new PDFTextStripper().getText(document);
        }
    }
}

package com.efedemirc.portfolio.cv;

import static org.assertj.core.api.Assertions.assertThat;

import com.efedemirc.portfolio.experience.ExperienceResponse;
import com.efedemirc.portfolio.profile.ProfileResponse;
import com.efedemirc.portfolio.project.ProjectResponse;
import com.efedemirc.portfolio.skill.SkillCategoryResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.interactive.action.PDActionURI;
import org.apache.pdfbox.pdmodel.interactive.annotation.PDAnnotationLink;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;

/** Reads the finished file back with PDFBox, so the tests see what a reader of the CV sees. */
class CvRendererTest {

    private static final ProfileResponse PROFILE = new ProfileResponse("Şule Işık Öğüç", "C++ & <Java> \"Dev\"",
            "ğüşıöç ĞÜŞİÖÇ äöüß é, Software, office, fitting, flow", "Potsdam, Germany", "me@example.com", "https://github.com/example",
            "https://www.linkedin.com/in/example/");
    private static final ProfileResponse MINIMAL = new ProfileResponse("A", "B", "C", null, null, null, null);
    private static final ExperienceResponse CURRENT_JOB = new ExperienceResponse(1L, "Company", "Developer", null,
            LocalDate.of(2026, 5, 1), null, List.of("First & second"));

    private final CvRenderer renderer = new CvRenderer();

    @Test
    void keepsSpecialCharactersReadableAndSelectable() throws IOException {
        try (var pdf = render(new CvContent(PROFILE, List.of(), List.of(), List.of()))) {
            assertThat(text(pdf)).contains("Şule Işık Öğüç", "C++ & <Java> \"Dev\"", "ğüşıöç ĞÜŞİÖÇ äöüß é, Software, office, fitting, flow",
                    "Potsdam, Germany | me@example.com | github.com/example | linkedin.com/in/example");
        }
    }

    @Test
    void embedsEveryFont() throws IOException {
        try (var pdf = render(new CvContent(PROFILE, List.of(CURRENT_JOB), List.of(), List.of()))) {
            var resources = pdf.getPage(0).getResources();
            var fonts = new ArrayList<String>();
            for (var name : resources.getFontNames()) {
                assertThat(resources.getFont(name).isEmbedded()).isTrue();
                fonts.add(resources.getFont(name).getName());
            }
            assertThat(fonts).hasSize(2).allMatch(name -> name.contains("SourceSans3"));
        }
    }

    @Test
    void linksCanBeClicked() throws IOException {
        var project = new ProjectResponse(1L, "Project", "Text", List.of("Java"), "https://github.com/example/p?a=1&b=2");
        try (var pdf = render(new CvContent(PROFILE, List.of(), List.of(project), List.of()))) {
            var targets = new ArrayList<String>();
            for (var annotation : pdf.getPage(0).getAnnotations()) {
                targets.add(((PDActionURI) ((PDAnnotationLink) annotation).getAction()).getURI());
            }
            assertThat(targets).containsExactlyInAnyOrder("mailto:me@example.com", "https://github.com/example",
                    "https://www.linkedin.com/in/example/", "https://github.com/example/p?a=1&b=2");
        }
    }

    @Test
    void neverBreaksAContactLinkSoItCanBeCopied() throws IOException {
        String url = "linkedin.com/in/a-long-name-with-hyphens-123456789";
        var profile = new ProfileResponse("A", "B", "C", "Potsdam, Germany", "a.long.address@example.com",
                "https://github.com/a-long-user-name", "https://www." + url);
        try (var pdf = render(new CvContent(profile, List.of(), List.of(), List.of()))) {
            assertThat(text(pdf)).contains(url);
        }
    }

    @Test
    void describesItselfToScreenReaders() throws IOException {
        try (var pdf = render(new CvContent(PROFILE, List.of(), List.of(), List.of()))) {
            assertThat(pdf.getDocumentInformation().getTitle()).isEqualTo("Şule Işık Öğüç - CV");
            assertThat(pdf.getDocumentCatalog().getLanguage()).isEqualTo("en");
            assertThat(pdf.getDocumentCatalog().getMarkInfo().isMarked()).isTrue();
        }
    }

    @Test
    void leavesOutWhatIsMissing() throws IOException {
        try (var pdf = render(new CvContent(MINIMAL, List.of(), List.of(), List.of()))) {
            assertThat(text(pdf).lines().map(String::strip).filter(line -> !line.isEmpty())).containsExactly("A", "B", "C");
        }
    }

    @Test
    void printsJobsAndSkillsInOrder() throws IOException {
        var pastJob = new ExperienceResponse(2L, "Old", "Intern", "Berlin", LocalDate.of(2025, 3, 1),
                LocalDate.of(2025, 12, 31), List.of("Learned"));
        try (var pdf = render(new CvContent(MINIMAL, List.of(CURRENT_JOB, pastJob), List.of(),
                List.of(new SkillCategoryResponse(1L, "Languages", List.of("Java", "SQL")))))) {
            assertThat(text(pdf)).containsSubsequence("Experience", "Developer", "Company | May 2026 - Present",
                    "First & second", "Intern", "Old, Berlin | Mar 2025 - Dec 2025", "Learned",
                    "Skills", "Languages: Java, SQL");
        }
    }

    @Test
    void continuesOnASecondPageAndKeepsLongWordsOnThePaper() throws IOException {
        String longWord = "x".repeat(300);
        var job = new ExperienceResponse(1L, "Company", "Developer", null, LocalDate.of(2026, 5, 1), null,
                List.of(longWord, "Last line"));
        try (var pdf = render(new CvContent(MINIMAL, Collections.nCopies(12, job), List.of(), List.of()))) {
            assertThat(pdf.getNumberOfPages()).isGreaterThan(1);
            var positions = new ArrayList<Float>();
            new PDFTextStripper() {
                @Override
                protected void writeString(String text, List<org.apache.pdfbox.text.TextPosition> characters) {
                    characters.forEach(character -> positions.add(character.getEndX()));
                }
            }.getText(pdf);
            assertThat(Collections.max(positions)).isLessThan(pdf.getPage(0).getMediaBox().getWidth());
        }
    }

    private PDDocument render(CvContent content) throws IOException {
        return Loader.loadPDF(renderer.render(content));
    }

    private static String text(PDDocument pdf) throws IOException {
        return new PDFTextStripper().getText(pdf);
    }
}

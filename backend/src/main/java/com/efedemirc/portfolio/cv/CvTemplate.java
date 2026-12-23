package com.efedemirc.portfolio.cv;

import com.efedemirc.portfolio.education.EducationResponse;
import com.efedemirc.portfolio.experience.ExperienceResponse;
import com.efedemirc.portfolio.language.LanguageResponse;
import com.efedemirc.portfolio.profile.ProfileResponse;
import com.efedemirc.portfolio.project.ProjectResponse;
import com.efedemirc.portfolio.skill.SkillCategoryResponse;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.web.util.HtmlUtils;

/** Writes the CV as XHTML. Every value from the database goes through {@link #text}, which escapes it. */
final class CvTemplate {

    // Same format as on the site, whatever the language of the server is
    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);

    // One such character would make the whole CV fail
    private static final Pattern NOT_ALLOWED_IN_XML =
            Pattern.compile("[^\\t\\n\\r\\x{20}-\\x{D7FF}\\x{E000}-\\x{FFFD}\\x{10000}-\\x{10FFFF}]");

    private CvTemplate() {
    }

    static String toXhtml(CvContent content, String css) {
        ProfileResponse profile = content.profile();
        String title = text(profile.fullName()) + " - CV";
        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                <title>%s</title>
                <meta name="subject" content="%s"/>
                <meta name="author" content="%s"/>
                <style>%s</style>
                </head>
                <body>
                <h1>%s</h1>
                <p class="headline">%s</p>
                <div class="contact">%s%s</div>
                <p>%s</p>
                %s%s%s%s%s</body>
                </html>
                """.formatted(title, title, text(profile.fullName()), css,
                text(profile.fullName()), text(profile.headline()), contactLine(
                        profile.location() == null ? "" : "<span>" + text(profile.location()) + "</span>",
                        profile.email() == null ? "" : link("mailto:" + profile.email(), profile.email())),
                contactLine(link(profile.githubUrl()), link(profile.linkedinUrl())),
                text(profile.summary()),
                section("Experience", content.experience(), CvTemplate::job),
                section("Education", content.education(), CvTemplate::degree),
                section("Projects", content.projects(), CvTemplate::project),
                section("Skills", content.skills(), CvTemplate::skills),
                languages(content.languages()));
    }

    private static String contactLine(String... parts) {
        String line = Stream.of(parts).filter(part -> !part.isEmpty()).collect(Collectors.joining("<span> | </span>"));
        return line.isEmpty() ? "" : "<p>" + line + "</p>";
    }

    private static <T> String section(String heading, List<T> items, Function<T, String> toXhtml) {
        return items.isEmpty() ? "" : "<h2>" + heading + "</h2>\n"
                + items.stream().map(toXhtml).collect(Collectors.joining());
    }

    private static String job(ExperienceResponse job) {
        return """
                <div class="entry">
                <h3>%s</h3>
                <p class="muted">%s</p>
                <ul>%s</ul>
                </div>
                """.formatted(text(job.jobTitle()),
                placeAndTime(job.companyName(), job.location(), job.startDate(), job.endDate()),
                job.highlights().stream().map(item -> "<li>" + text(item) + "</li>").collect(Collectors.joining()));
    }

    private static String degree(EducationResponse education) {
        return """
                <div class="entry">
                <h3>%s</h3>
                <p class="muted">%s</p>
                </div>
                """.formatted(text(education.degree()), placeAndTime(
                education.institution(), education.location(), education.startDate(), education.endDate()));
    }

    private static String placeAndTime(String name, String location, LocalDate start, LocalDate end) {
        return text(location == null ? name : name + ", " + location)
                + " | " + MONTH.format(start) + " - " + (end == null ? "Present" : MONTH.format(end));
    }

    private static String project(ProjectResponse project) {
        return """
                <div class="entry">
                <h3>%s</h3>
                <p>%s</p>
                <p class="muted"><span>%s</span>%s</p>
                </div>
                """.formatted(text(project.title()), text(project.description()),
                text(String.join(", ", project.technologies())),
                project.githubUrl() == null ? "" : "<span> | </span>" + link(project.githubUrl()));
    }

    private static String skills(SkillCategoryResponse category) {
        return "<p class=\"skills\"><strong>%s:</strong> %s</p>\n"
                .formatted(text(category.name()), text(String.join(", ", category.skills())));
    }

    /** All on one line, because the CV should fit on one page. */
    private static String languages(List<LanguageResponse> languages) {
        return languages.isEmpty() ? "" : "<h2>Languages</h2>\n<p>" + languages.stream()
                .map(language -> text(language.name() + " (" + language.level() + ")"))
                .collect(Collectors.joining(", ")) + "</p>\n";
    }

    /** A web address is shown without "https://www.", so it stays readable on paper. */
    private static String link(String url) {
        return url == null ? "" : link(url, url.replaceFirst("^https?://(www\\.)?", "").replaceFirst("/$", ""));
    }

    /** The renderer uses the title as the name of the link for screen readers. */
    private static String link(String url, String label) {
        return "<a href=\"" + text(url) + "\" title=\"" + text(label) + "\">" + text(label) + "</a>";
    }

    private static String text(String value) {
        // With UTF-8, only the characters with a meaning in XML are escaped
        return HtmlUtils.htmlEscape(NOT_ALLOWED_IN_XML.matcher(value).replaceAll(""), "UTF-8");
    }
}

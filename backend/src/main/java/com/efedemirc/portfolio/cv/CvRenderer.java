package com.efedemirc.portfolio.cv;

import com.openhtmltopdf.outputdevice.helper.BaseRendererBuilder.FontStyle;
import com.openhtmltopdf.outputdevice.helper.ExternalResourceControlPriority;
import com.openhtmltopdf.pdfboxout.PDFontSupplier;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.openhtmltopdf.util.XRLog;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import org.apache.fontbox.ttf.TTFParser;
import org.apache.fontbox.ttf.TrueTypeFont;
import org.apache.pdfbox.io.RandomAccessReadBuffer;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/** Turns the content into a PDF. The fonts are part of the application, a server has none installed. */
@Component
class CvRenderer {

    private static final String FONT = "Source Sans 3";

    private final byte[] regular = read("fonts/SourceSans3-Regular.ttf");
    private final byte[] semibold = read("fonts/SourceSans3-Semibold.ttf");
    private final String css = new String(read("cv/cv.css"), StandardCharsets.UTF_8);

    CvRenderer() {
        // It reports every step, only the problems are interesting
        XRLog.listRegisteredLoggers().forEach(logger -> XRLog.setLevel(logger, Level.WARNING));
    }

    byte[] render(CvContent content) {
        var output = new ByteArrayOutputStream();
        var builder = new PdfRendererBuilder();
        builder.useFastMode();
        builder.usePdfUaAccessibility(true); // headings, lists and links are marked for screen readers
        // The template needs no other files, so nothing may be loaded from the network or the disk
        builder.useExternalResourceAccessControl(
                (uri, type) -> false, ExternalResourceControlPriority.RUN_BEFORE_RESOLVING_URI);
        builder.withHtmlContent(CvTemplate.toXhtml(content, css), null);
        builder.toStream(output);
        try (var document = new PDDocument()) {
            builder.usePDDocument(document);
            builder.useFont(font(document, regular), FONT, 400, FontStyle.NORMAL, true);
            builder.useFont(font(document, semibold), FONT, 600, FontStyle.NORMAL, true);
            builder.run();
        } catch (IOException e) {
            throw new UncheckedIOException("The CV could not be rendered", e);
        }
        return output.toByteArray();
    }

    /**
     * Without ligatures: PDFBox would draw "ft" as one glyph that has no text behind it, so searching or
     * copying "Software" would give "So ware".
     */
    private static PDFontSupplier font(PDDocument document, byte[] file) throws IOException {
        TrueTypeFont font = new TTFParser().parse(new RandomAccessReadBuffer(file));
        font.setEnableGsub(false);
        return new PDFontSupplier(PDType0Font.load(document, font, true));
    }

    private static byte[] read(String path) {
        try {
            return new ClassPathResource(path).getContentAsByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}

package com.efedemirc.portfolio.common;

import java.util.List;
import java.util.regex.Pattern;

/** Tidies text from the admin forms before it is validated. */
public final class InputText {

    // Pasted text can contain these. PostgreSQL refuses some of them, and nobody can see them in a form.
    private static final Pattern INVISIBLE = Pattern.compile("[\\p{Cntrl}\\u200B\\uFEFF&&[^\\r\\n\\t]]");
    private static final Pattern SURROUNDING_SPACE = Pattern.compile("(?U)\\A\\s+|\\s+\\z");

    private InputText() {
    }

    /** Removes invisible characters and surrounding spaces. An empty form field becomes null, so it is stored as "no value". */
    public static String clean(String text) {
        if (text == null) {
            return null;
        }
        String cleaned = SURROUNDING_SPACE.matcher(INVISIBLE.matcher(text).replaceAll("")).replaceAll("");
        return cleaned.isEmpty() ? null : cleaned;
    }

    public static List<String> clean(List<String> items) {
        return items == null ? null : items.stream().map(InputText::clean).toList();
    }
}

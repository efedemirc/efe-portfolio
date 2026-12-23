package com.efedemirc.portfolio.common;

import java.util.List;

/** Tidies text from the admin forms before it is validated. */
public final class InputText {

    private InputText() {
    }

    /** Removes surrounding spaces. An empty form field becomes null, so it is stored as "no value". */
    public static String clean(String text) {
        return text == null || text.isBlank() ? null : text.strip();
    }

    public static List<String> clean(List<String> items) {
        return items == null ? null : items.stream().map(InputText::clean).toList();
    }
}

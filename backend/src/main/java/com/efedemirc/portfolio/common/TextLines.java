package com.efedemirc.portfolio.common;

import java.util.List;

/** Short lists are stored as text with one item per line. This is the one place that splits them. */
public final class TextLines {

    private TextLines() {
    }

    public static List<String> toList(String text) {
        return text.lines()
                .map(String::strip)
                .filter(line -> !line.isEmpty())
                .toList();
    }
}

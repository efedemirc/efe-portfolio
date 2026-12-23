package com.efedemirc.portfolio.common;

import jakarta.validation.constraints.NotNull;
import java.util.HashSet;
import java.util.List;

/** All ids of a list in the order the admin wants to see them. */
public record OrderRequest(@NotNull List<@NotNull Long> ids) {

    /** False if an item is missing, unknown or listed twice, for example because the list has changed meanwhile. */
    public boolean matches(List<Long> currentIds) {
        return ids.size() == currentIds.size() && new HashSet<>(ids).equals(new HashSet<>(currentIds));
    }
}

package com.efedemirc.portfolio.language;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A spoken language. Programming languages are skills. */
@Entity
@Table(name = "language")
public class Language {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    /** "Native" or a CEFR level such as C1. */
    @Column(nullable = false)
    private String level;

    /** Lowest first. */
    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    protected Language() {
        // required by JPA
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getLevel() {
        return level;
    }

    public int getSortOrder() {
        return sortOrder;
    }
}

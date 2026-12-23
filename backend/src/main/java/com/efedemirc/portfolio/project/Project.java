package com.efedemirc.portfolio.project;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** One project shown on the site. */
@Entity
@Table(name = "project")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "text")
    private String description;

    /** One technology per line. */
    @Column(nullable = false, columnDefinition = "text")
    private String technologies;

    @Column(name = "github_url")
    private String githubUrl;

    @Column(nullable = false)
    private int year;

    /** Lowest first. */
    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    protected Project() {
        // required by JPA
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getTechnologies() {
        return technologies;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public int getYear() {
        return year;
    }

    public int getSortOrder() {
        return sortOrder;
    }
}

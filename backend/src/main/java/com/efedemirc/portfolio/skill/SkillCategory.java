package com.efedemirc.portfolio.skill;

import com.efedemirc.portfolio.common.TextLines;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A named group of skills, for example "Backend". */
@Entity
@Table(name = "skill_category")
public class SkillCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    /** One skill per line. */
    @Column(nullable = false, columnDefinition = "text")
    private String skills;

    /** Lowest first. */
    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    protected SkillCategory() {
        // required by JPA
    }

    SkillCategory(SkillCategoryRequest request, int sortOrder) {
        update(request);
        this.sortOrder = sortOrder;
    }

    final void update(SkillCategoryRequest request) {
        name = request.name();
        skills = TextLines.fromList(request.skills());
    }

    void moveTo(int sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSkills() {
        return skills;
    }

    public int getSortOrder() {
        return sortOrder;
    }
}

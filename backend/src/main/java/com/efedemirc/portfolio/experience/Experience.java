package com.efedemirc.portfolio.experience;

import com.efedemirc.portfolio.common.TextLines;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

/** One job in the work history. */
@Entity
@Table(name = "experience")
public class Experience {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company", nullable = false)
    private String companyName;

    @Column(name = "role", nullable = false)
    private String jobTitle;

    private String location;

    /** One bullet point per line. */
    @Column(name = "description", nullable = false, columnDefinition = "text")
    private String jobDescription;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    /** Null means this is the current job. */
    @Column(name = "end_date")
    private LocalDate endDate;

    protected Experience() {
        // required by JPA
    }

    Experience(ExperienceRequest request) {
        update(request);
    }

    final void update(ExperienceRequest request) {
        companyName = request.companyName();
        jobTitle = request.jobTitle();
        location = request.location();
        startDate = request.startDate();
        endDate = request.endDate();
        jobDescription = TextLines.fromList(request.highlights());
    }

    public Long getId() {
        return id;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public String getLocation() {
        return location;
    }

    public String getJobDescription() {
        return jobDescription;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }
}

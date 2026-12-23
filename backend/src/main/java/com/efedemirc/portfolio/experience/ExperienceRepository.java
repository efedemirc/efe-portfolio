package com.efedemirc.portfolio.experience;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExperienceRepository extends JpaRepository<Experience, Long> {

    // The id breaks ties, so jobs with the same start date always keep the same order.
    List<Experience> findAllByOrderByStartDateDescIdDesc();
}

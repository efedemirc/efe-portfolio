package com.efedemirc.portfolio.education;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EducationRepository extends JpaRepository<Education, Long> {

    // The id breaks ties, so degrees with the same start date always keep the same order.
    List<Education> findAllByOrderByStartDateDescIdDesc();
}

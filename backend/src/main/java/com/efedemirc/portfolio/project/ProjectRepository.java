package com.efedemirc.portfolio.project;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    // The id breaks ties, so projects with the same sort order always keep the same order.
    List<Project> findAllByOrderBySortOrderAscIdAsc();

    Optional<Project> findFirstByOrderBySortOrderDesc();
}

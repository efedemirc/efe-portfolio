package com.efedemirc.portfolio.language;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LanguageRepository extends JpaRepository<Language, Long> {

    // The id breaks ties, so languages with the same sort order always keep the same order.
    List<Language> findAllByOrderBySortOrderAscIdAsc();
}

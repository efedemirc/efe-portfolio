package com.efedemirc.portfolio.language;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LanguageService {

    private final LanguageRepository repository;

    public LanguageService(LanguageRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<LanguageResponse> getAll() {
        return repository.findAllByOrderBySortOrderAscIdAsc().stream()
                .map(LanguageResponse::from)
                .toList();
    }
}

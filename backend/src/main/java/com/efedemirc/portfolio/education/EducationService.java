package com.efedemirc.portfolio.education;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EducationService {

    private final EducationRepository repository;

    public EducationService(EducationRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<EducationResponse> getAll() {
        return repository.findAllByOrderByStartDateDescIdDesc().stream()
                .map(EducationResponse::from)
                .toList();
    }
}

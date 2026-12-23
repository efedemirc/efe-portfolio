package com.efedemirc.portfolio.skill;

import com.efedemirc.portfolio.common.OrderRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Everything under /api/admin needs the admin login, see SecurityConfig. */
@RestController
@RequestMapping("/api/admin/skills")
public class SkillAdminController {

    private final SkillService service;

    public SkillAdminController(SkillService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SkillCategoryResponse create(@Valid @RequestBody SkillCategoryRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public SkillCategoryResponse update(@PathVariable Long id, @Valid @RequestBody SkillCategoryRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @PutMapping("/order")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reorder(@Valid @RequestBody OrderRequest order) {
        service.reorder(order);
    }
}

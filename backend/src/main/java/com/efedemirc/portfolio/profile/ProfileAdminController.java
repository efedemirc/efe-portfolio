package com.efedemirc.portfolio.profile;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Everything under /api/admin needs the admin login, see SecurityConfig. */
@RestController
@RequestMapping("/api/admin/profile")
public class ProfileAdminController {

    private final ProfileService service;

    public ProfileAdminController(ProfileService service) {
        this.service = service;
    }

    @PutMapping
    public ProfileResponse update(@Valid @RequestBody ProfileRequest request) {
        return service.update(request);
    }
}

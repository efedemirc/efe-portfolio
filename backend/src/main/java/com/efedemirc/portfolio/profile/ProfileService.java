package com.efedemirc.portfolio.profile;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProfileService {

    static final long PROFILE_ID = 1L;

    private final ProfileRepository repository;

    public ProfileService(ProfileRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public ProfileResponse getProfile() {
        return ProfileResponse.from(find());
    }

    @Transactional
    public ProfileResponse update(ProfileRequest request) {
        Profile profile = find();
        profile.update(request);
        return ProfileResponse.from(profile);
    }

    private Profile find() {
        return repository.findById(PROFILE_ID)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found"));
    }
}

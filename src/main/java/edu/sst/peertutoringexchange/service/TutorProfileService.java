package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutorProfileCreateRequest;
import edu.sst.peertutoringexchange.dto.TutorProfilePatchRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class TutorProfileService {

    private final TutorProfileRepository tutorProfileRepository;

    public TutorProfileService(TutorProfileRepository tutorProfileRepository) {
        this.tutorProfileRepository = tutorProfileRepository;
    }

    @Transactional
    public TutorProfileResponse create(TutorProfileCreateRequest request) {
        String email = request.email().trim();
        if (tutorProfileRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already in use: " + email);
        }

        TutorProfile profile = new TutorProfile();
        profile.setName(request.name().trim());
        profile.setEmail(email);
        profile.setBio(request.bio().trim());
        profile.setTags(normalizeTags(request.tags()));

        TutorProfile saved = tutorProfileRepository.save(profile);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> findAll() {
        return tutorProfileRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TutorProfileResponse findById(Long id) {
        TutorProfile profile = getProfileOrThrow(id);
        return toResponse(profile);
    }

    @Transactional
    public TutorProfileResponse replace(Long id, TutorProfileReplaceRequest request) {
        TutorProfile existing = getProfileOrThrow(id);
        String email = request.email().trim();
        ensureEmailAvailable(email, id);

        existing.setName(request.name().trim());
        existing.setEmail(email);
        existing.setBio(request.bio().trim());
        existing.setTags(normalizeTags(request.tags()));

        TutorProfile saved = tutorProfileRepository.save(existing);
        return toResponse(saved);
    }

    @Transactional
    public TutorProfileResponse patch(Long id, TutorProfilePatchRequest request) {
        TutorProfile existing = getProfileOrThrow(id);

        if (request.name() != null) {
            if (request.name().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tutor name cannot be blank");
            }
            existing.setName(request.name().trim());
        }

        if (request.email() != null) {
            if (request.email().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Contact email cannot be blank");
            }
            String email = request.email().trim();
            ensureEmailAvailable(email, id);
            existing.setEmail(email);
        }

        if (request.bio() != null) {
            if (request.bio().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bio cannot be blank");
            }
            existing.setBio(request.bio().trim());
        }

        if (request.tags() != null) {
            existing.setTags(normalizeTags(request.tags()));
        }

        TutorProfile saved = tutorProfileRepository.save(existing);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Search tag cannot be blank");
        }
        return tutorProfileRepository.findDistinctByTag(tag.trim()).stream()
                .map(this::toResponse)
                .toList();
    }

    private TutorProfile getProfileOrThrow(Long id) {
        return tutorProfileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutor profile not found: " + id));
    }

    private void ensureEmailAvailable(String email, Long currentProfileId) {
        tutorProfileRepository.findByEmailIgnoreCase(email)
                .filter(other -> !other.getId().equals(currentProfileId))
                .ifPresent(other -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already in use: " + email);
                });
    }

    private Set<String> normalizeTags(List<String> tags) {
        Set<String> normalized = new LinkedHashSet<>();
        if (tags != null) {
            for (String tag : tags) {
                if (tag != null && !tag.isBlank()) {
                    normalized.add(tag.trim());
                }
            }
        }
        return normalized;
    }

    private TutorProfileResponse toResponse(TutorProfile profile) {
        return new TutorProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getEmail(),
                profile.getBio(),
                List.copyOf(profile.getTags())
        );
    }
}

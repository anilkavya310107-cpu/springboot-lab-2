package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.TutorProfileCreateRequest;
import edu.sst.peertutoringexchange.dto.TutorProfilePatchRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileResponse;
import edu.sst.peertutoringexchange.service.TutorProfileService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/profiles")
public class TutorProfileController {

    private final TutorProfileService tutorProfileService;

    public TutorProfileController(TutorProfileService tutorProfileService) {
        this.tutorProfileService = tutorProfileService;
    }

    @PostMapping
    public ResponseEntity<TutorProfileResponse> create(@Valid @RequestBody TutorProfileCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tutorProfileService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<TutorProfileResponse>> findAll() {
        return ResponseEntity.ok(tutorProfileService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TutorProfileResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(tutorProfileService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TutorProfileResponse> replace(
            @PathVariable Long id,
            @Valid @RequestBody TutorProfileReplaceRequest request
    ) {
        return ResponseEntity.ok(tutorProfileService.replace(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TutorProfileResponse> patch(
            @PathVariable Long id,
            @Valid @RequestBody TutorProfilePatchRequest request
    ) {
        return ResponseEntity.ok(tutorProfileService.patch(id, request));
    }

    @GetMapping("/search")
    public ResponseEntity<List<TutorProfileResponse>> searchByTag(@RequestParam String tag) {
        return ResponseEntity.ok(tutorProfileService.searchByTag(tag));
    }
}

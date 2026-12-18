package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.TutoringOfferCreateRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferPatchRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferResponse;
import edu.sst.peertutoringexchange.service.TutoringOfferService;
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
@RequestMapping("/api/listings")
public class TutoringOfferController {

    private final TutoringOfferService tutoringOfferService;

    public TutoringOfferController(TutoringOfferService tutoringOfferService) {
        this.tutoringOfferService = tutoringOfferService;
    }

    @PostMapping
    public ResponseEntity<TutoringOfferResponse> create(@Valid @RequestBody TutoringOfferCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tutoringOfferService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<TutoringOfferResponse>> findAll() {
        return ResponseEntity.ok(tutoringOfferService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TutoringOfferResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(tutoringOfferService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TutoringOfferResponse> replace(
            @PathVariable Long id,
            @Valid @RequestBody TutoringOfferReplaceRequest request
    ) {
        return ResponseEntity.ok(tutoringOfferService.replace(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TutoringOfferResponse> patch(
            @PathVariable Long id,
            @Valid @RequestBody TutoringOfferPatchRequest request
    ) {
        return ResponseEntity.ok(tutoringOfferService.patch(id, request));
    }

    @GetMapping("/search")
    public ResponseEntity<List<TutoringOfferResponse>> searchByTag(@RequestParam String tag) {
        return ResponseEntity.ok(tutoringOfferService.searchByTag(tag));
    }

    @GetMapping("/by-owner/{ownerId}")
    public ResponseEntity<List<TutoringOfferResponse>> findByOwnerId(@PathVariable Long ownerId) {
        return ResponseEntity.ok(tutoringOfferService.findByOwnerId(ownerId));
    }
}

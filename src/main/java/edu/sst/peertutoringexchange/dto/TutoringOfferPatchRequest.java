package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record TutoringOfferPatchRequest(
        String title,

        @Size(max = 2000, message = "Description must be at most 2000 characters")
        String description,

        List<@NotBlank(message = "Tags cannot be blank") String> tags,

        Long ownerId
) {
}

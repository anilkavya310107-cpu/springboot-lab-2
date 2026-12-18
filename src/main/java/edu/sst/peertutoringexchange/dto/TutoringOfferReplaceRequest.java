package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record TutoringOfferReplaceRequest(
        @NotBlank(message = "Offer title is required")
        String title,

        @NotBlank(message = "Description is required")
        @Size(max = 2000, message = "Description must be at most 2000 characters")
        String description,

        @NotNull(message = "Tags list is required")
        List<@NotBlank(message = "Tags cannot be blank") String> tags,

        @NotNull(message = "Owner ID is required")
        Long ownerId
) {
}

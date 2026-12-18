package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record TutorProfileReplaceRequest(
        @NotBlank(message = "Tutor name is required")
        String name,

        @NotBlank(message = "Contact email is required")
        @Email(message = "Contact email must be valid")
        String email,

        @NotBlank(message = "Bio is required")
        @Size(max = 1000, message = "Bio must be at most 1000 characters")
        String bio,

        @NotNull(message = "Tags list is required")
        List<@NotBlank(message = "Tags cannot be blank") String> tags
) {
}

package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record TutorProfilePatchRequest(
        String name,

        @Email(message = "Contact email must be valid")
        String email,

        @Size(max = 1000, message = "Bio must be at most 1000 characters")
        String bio,

        List<@NotBlank(message = "Tags cannot be blank") String> tags
) {
}

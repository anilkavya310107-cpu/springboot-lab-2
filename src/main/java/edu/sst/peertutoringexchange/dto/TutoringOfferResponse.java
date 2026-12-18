package edu.sst.peertutoringexchange.dto;

import java.util.List;

public record TutoringOfferResponse(
        Long id,
        String title,
        String description,
        List<String> tags,
        Long ownerId,
        String ownerName
) {
}

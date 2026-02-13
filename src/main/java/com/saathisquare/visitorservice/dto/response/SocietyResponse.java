package com.saathisquare.visitorservice.dto.response;

import java.util.UUID;

public record SocietyResponse(
        UUID societyId,
        String name,
        String address,
        String city,
        String state,
        String pincode,
        String country
) {
}


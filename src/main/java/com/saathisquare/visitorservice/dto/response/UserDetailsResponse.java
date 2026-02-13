package com.saathisquare.visitorservice.dto.response;

import java.util.UUID;

public record UserDetailsResponse(
        UUID id,
        String username,
        String email,
        String fullName,
        String firstName,
        String lastName,
        String roleName,
        String phoneNumber
) {
}


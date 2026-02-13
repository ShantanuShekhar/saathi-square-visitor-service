package com.saathisquare.visitorservice.dto.request;

import com.saathisquare.visitorservice.enums.VisitorType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.UUID;

public record CreateVisitorRequest(
        @NotBlank(message = "Visitor name is required")
        @Size(max = 100, message = "Visitor name must not exceed 100 characters")
        String visitorName,

        @NotBlank(message = "Phone number is required")
        @Size(max = 20, message = "Phone number must not exceed 20 characters")
        String phoneNumber,

        @Size(max = 100, message = "Email must not exceed 100 characters")
        String email,

        @NotNull(message = "Visitor type is required")
        VisitorType visitorType,

        @NotNull(message = "Society ID is required")
        UUID societyId,

        UUID flatId,

        @NotNull(message = "Expected arrival time is required")
        LocalDateTime expectedArrivalTime,

        LocalDateTime expectedDepartureTime,

        String idType,
        String idNumber,
        String idProofUrl,
        String photoUrl,
        String purpose,
        String vehicleNumber,
        String vehicleType,
        Integer numberOfVisitors,
        Boolean isPreApproved,
        Boolean isRecurring
) {
    public CreateVisitorRequest {
        if (numberOfVisitors == null || numberOfVisitors < 1) {
            numberOfVisitors = 1;
        }
        if (isPreApproved == null) {
            isPreApproved = false;
        }
        if (isRecurring == null) {
            isRecurring = false;
        }
    }
}


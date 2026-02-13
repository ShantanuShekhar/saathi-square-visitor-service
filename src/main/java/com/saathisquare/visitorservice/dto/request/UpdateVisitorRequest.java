package com.saathisquare.visitorservice.dto.request;

import com.saathisquare.visitorservice.enums.VisitorStatus;
import com.saathisquare.visitorservice.enums.VisitorType;

import java.time.LocalDateTime;
import java.util.UUID;

public record UpdateVisitorRequest(
        String visitorName,
        String phoneNumber,
        String email,
        VisitorType visitorType,
        UUID flatId,
        String idType,
        String idNumber,
        String idProofUrl,
        String photoUrl,
        String purpose,
        String vehicleNumber,
        String vehicleType,
        Integer numberOfVisitors,
        LocalDateTime expectedArrivalTime,
        LocalDateTime expectedDepartureTime,
        VisitorStatus status,
        String remarks,
        String rejectionReason
) {
}


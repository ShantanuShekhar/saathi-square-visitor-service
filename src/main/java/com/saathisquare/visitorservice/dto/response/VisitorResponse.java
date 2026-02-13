package com.saathisquare.visitorservice.dto.response;

import com.saathisquare.visitorservice.enums.VisitorStatus;
import com.saathisquare.visitorservice.enums.VisitorType;

import java.time.LocalDateTime;
import java.util.UUID;

public record VisitorResponse(
        UUID visitorId,
        String visitorCode,
        String visitorName,
        String phoneNumber,
        String email,
        String idType,
        String idNumber,
        String idProofUrl,
        String photoUrl,
        VisitorType visitorType,
        VisitorStatus status,
        UUID societyId,
        UUID flatId,
        UUID hostId,
        String hostName,
        String purpose,
        LocalDateTime expectedArrivalTime,
        LocalDateTime expectedDepartureTime,
        LocalDateTime actualArrivalTime,
        LocalDateTime actualDepartureTime,
        String vehicleNumber,
        String vehicleType,
        Integer numberOfVisitors,
        Boolean isPreApproved,
        Boolean isRecurring,
        String qrCode,
        String gatePassNumber,
        UUID checkedInBy,
        String checkedInByName,
        UUID checkedOutBy,
        String checkedOutByName,
        String remarks,
        String rejectionReason,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}


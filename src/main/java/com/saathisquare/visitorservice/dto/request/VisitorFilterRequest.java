package com.saathisquare.visitorservice.dto.request;

import com.saathisquare.visitorservice.enums.VisitorStatus;
import com.saathisquare.visitorservice.enums.VisitorType;

import java.util.UUID;

public record VisitorFilterRequest(
        UUID societyId,
        VisitorStatus status,
        VisitorType visitorType,
        UUID flatId,
        UUID hostId,
        String searchTerm,
        int pageNo,
        int pageSize
) {
    public VisitorFilterRequest {
        if (pageNo < 1) pageNo = 1;
        if (pageSize < 1) pageSize = 10;
        if (pageSize > 100) pageSize = 100;
    }
}


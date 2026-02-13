package com.saathisquare.visitorservice.service;

import com.saathisquare.visitorservice.dto.request.CreateVisitorRequest;
import com.saathisquare.visitorservice.dto.request.UpdateVisitorRequest;
import com.saathisquare.visitorservice.dto.request.VisitorFilterRequest;
import com.saathisquare.visitorservice.dto.response.PaginatedResponse;
import com.saathisquare.visitorservice.dto.response.VisitorResponse;
import com.saathisquare.visitorservice.util.Response;

import java.util.List;
import java.util.UUID;

public interface VisitorService {
    Response<VisitorResponse> createVisitor(CreateVisitorRequest request, UUID hostId, UUID createdBy);
    Response<VisitorResponse> updateVisitor(UUID visitorId, UpdateVisitorRequest request, UUID updatedBy);
    Response<VisitorResponse> getVisitorById(UUID visitorId);
    Response<VisitorResponse> getVisitorByCode(String visitorCode);
    Response<VisitorResponse> getVisitorByGatePass(String gatePassNumber);
    Response<PaginatedResponse<VisitorResponse>> getVisitorsBySociety(UUID societyId, int pageNo, int pageSize);
    Response<PaginatedResponse<VisitorResponse>> getVisitorsByHost(UUID hostId, int pageNo, int pageSize);
    Response<PaginatedResponse<VisitorResponse>> getVisitorsByFlat(UUID flatId, int pageNo, int pageSize);
    Response<PaginatedResponse<VisitorResponse>> getFilteredVisitors(VisitorFilterRequest request);
    Response<List<VisitorResponse>> getCurrentlyCheckedInVisitors(UUID societyId);
    Response<List<VisitorResponse>> getTodayExpectedVisitors(UUID societyId);
    Response<String> approveVisitor(UUID visitorId, UUID approvedBy);
    Response<String> rejectVisitor(UUID visitorId, String rejectionReason, UUID rejectedBy);
    Response<String> checkInVisitor(UUID visitorId, UUID checkedInBy);
    Response<String> checkOutVisitor(UUID visitorId, UUID checkedOutBy);
    Response<String> cancelVisitor(UUID visitorId, UUID cancelledBy);
    Response<String> deleteVisitor(UUID visitorId, UUID deletedBy);
}


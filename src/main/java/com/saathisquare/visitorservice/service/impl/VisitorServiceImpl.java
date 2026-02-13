package com.saathisquare.visitorservice.service.impl;

import com.saathisquare.visitorservice.dto.request.CreateVisitorRequest;
import com.saathisquare.visitorservice.dto.request.UpdateVisitorRequest;
import com.saathisquare.visitorservice.dto.request.VisitorFilterRequest;
import com.saathisquare.visitorservice.dto.response.PaginatedResponse;
import com.saathisquare.visitorservice.dto.response.VisitorResponse;
import com.saathisquare.visitorservice.enums.VisitorStatus;
import com.saathisquare.visitorservice.enums.VisitorType;
import com.saathisquare.visitorservice.exception.BusinessException;
import com.saathisquare.visitorservice.exception.ResourceNotFoundException;
import com.saathisquare.visitorservice.model.Visitor;
import com.saathisquare.visitorservice.repository.VisitorRepository;
import com.saathisquare.visitorservice.service.VisitorService;
import com.saathisquare.visitorservice.client.RbacClient;
import com.saathisquare.visitorservice.client.SocietyClient;
import com.saathisquare.visitorservice.dto.response.SocietyResponse;
import org.springframework.http.ResponseEntity;
import com.saathisquare.visitorservice.util.Constants;
import com.saathisquare.visitorservice.util.QRCodeGenerator;
import com.saathisquare.visitorservice.util.Response;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VisitorServiceImpl implements VisitorService {

    private static final Logger LOGGER = LoggerFactory.getLogger(VisitorServiceImpl.class);
    private final VisitorRepository visitorRepository;
    private final RbacClient rbacClient;
    private final SocietyClient societyClient;
    private final QRCodeGenerator qrCodeGenerator;

    @Override
    @Transactional
    public Response<VisitorResponse> createVisitor(CreateVisitorRequest request, UUID hostId, UUID createdBy) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] Creating visitor: visitorName={}, visitorType={}, societyId={}, hostId={}",
                   correlationId, request.visitorName(), request.visitorType(), request.societyId(), hostId);

        // Validate society exists
        try {
            ResponseEntity<com.saathisquare.visitorservice.util.Response<SocietyResponse>> societyResponse = 
                    societyClient.getSocietyById(request.societyId().toString(), hostId.toString());
            if (societyResponse.getBody() == null || societyResponse.getBody().getData() == null) {
                throw new BusinessException("INVALID_SOCIETY", "Society not found or user does not have access");
            }
        } catch (Exception e) {
            LOGGER.warn("[{}] Society validation failed: {}", correlationId, e.getMessage());
            throw new BusinessException("INVALID_SOCIETY", "Society not found or user does not have access");
        }

        // Generate unique visitor code
        String visitorCode = generateVisitorCode();

        // Generate gate pass number
        String gatePassNumber = generateGatePassNumber();

        VisitorStatus initialStatus = request.isPreApproved() ? VisitorStatus.APPROVED : VisitorStatus.PENDING;

        Visitor visitor = Visitor.builder()
                .visitorCode(visitorCode)
                .visitorName(request.visitorName())
                .phoneNumber(request.phoneNumber())
                .email(request.email())
                .idType(request.idType())
                .idNumber(request.idNumber())
                .idProofUrl(request.idProofUrl())
                .photoUrl(request.photoUrl())
                .visitorType(request.visitorType())
                .status(initialStatus)
                .societyId(request.societyId())
                .flatId(request.flatId())
                .hostId(hostId)
                .createdBy(createdBy)
                .purpose(request.purpose())
                .expectedArrivalTime(request.expectedArrivalTime())
                .expectedDepartureTime(request.expectedDepartureTime())
                .vehicleNumber(request.vehicleNumber())
                .vehicleType(request.vehicleType())
                .numberOfVisitors(request.numberOfVisitors())
                .isPreApproved(request.isPreApproved())
                .isRecurring(request.isRecurring())
                .gatePassNumber(gatePassNumber)
                .isDeleted(false)
                .build();

        visitor = visitorRepository.save(visitor);

        // Generate QR code after visitor is saved (so we have visitorId)
        String qrCodeData = qrCodeGenerator.generateVisitorQRCodeData(
                visitorCode, 
                visitor.getVisitorId().toString(), 
                request.societyId().toString()
        );
        String qrCodeBase64 = qrCodeGenerator.generateQRCodeBase64(qrCodeData);
        visitor.setQrCode(qrCodeBase64);
        visitor = visitorRepository.save(visitor);

        LOGGER.info("[{}] Visitor created successfully: visitorId={}, visitorCode={}, gatePassNumber={}",
                   correlationId, visitor.getVisitorId(), visitorCode, gatePassNumber);

        return buildVisitorResponse(visitor);
    }

    @Override
    @Transactional
    public Response<VisitorResponse> updateVisitor(UUID visitorId, UpdateVisitorRequest request, UUID updatedBy) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] Updating visitor: visitorId={}", correlationId, visitorId);

        Visitor visitor = visitorRepository.findById(visitorId)
                .orElseThrow(() -> new ResourceNotFoundException("Visitor not found with id: " + visitorId));

        if (visitor.getIsDeleted()) {
            throw new ResourceNotFoundException("Visitor not found with id: " + visitorId);
        }

        // Update fields if provided
        if (request.visitorName() != null) visitor.setVisitorName(request.visitorName());
        if (request.phoneNumber() != null) visitor.setPhoneNumber(request.phoneNumber());
        if (request.email() != null) visitor.setEmail(request.email());
        if (request.visitorType() != null) visitor.setVisitorType(request.visitorType());
        if (request.flatId() != null) visitor.setFlatId(request.flatId());
        if (request.idType() != null) visitor.setIdType(request.idType());
        if (request.idNumber() != null) visitor.setIdNumber(request.idNumber());
        if (request.idProofUrl() != null) visitor.setIdProofUrl(request.idProofUrl());
        if (request.photoUrl() != null) visitor.setPhotoUrl(request.photoUrl());
        if (request.purpose() != null) visitor.setPurpose(request.purpose());
        if (request.vehicleNumber() != null) visitor.setVehicleNumber(request.vehicleNumber());
        if (request.vehicleType() != null) visitor.setVehicleType(request.vehicleType());
        if (request.numberOfVisitors() != null) visitor.setNumberOfVisitors(request.numberOfVisitors());
        if (request.expectedArrivalTime() != null) visitor.setExpectedArrivalTime(request.expectedArrivalTime());
        if (request.expectedDepartureTime() != null) visitor.setExpectedDepartureTime(request.expectedDepartureTime());
        if (request.status() != null) visitor.setStatus(request.status());
        if (request.remarks() != null) visitor.setRemarks(request.remarks());
        if (request.rejectionReason() != null) visitor.setRejectionReason(request.rejectionReason());

        visitor = visitorRepository.save(visitor);

        LOGGER.info("[{}] Visitor updated successfully: visitorId={}", correlationId, visitorId);
        return buildVisitorResponse(visitor);
    }

    @Override
    @Transactional(readOnly = true)
    public Response<VisitorResponse> getVisitorById(UUID visitorId) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] Fetching visitor by ID: visitorId={}", correlationId, visitorId);

        Visitor visitor = visitorRepository.findById(visitorId)
                .orElseThrow(() -> new ResourceNotFoundException("Visitor not found with id: " + visitorId));

        if (visitor.getIsDeleted()) {
            throw new ResourceNotFoundException("Visitor not found with id: " + visitorId);
        }

        return buildVisitorResponse(visitor);
    }

    @Override
    @Transactional(readOnly = true)
    public Response<VisitorResponse> getVisitorByCode(String visitorCode) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] Fetching visitor by code: visitorCode={}", correlationId, visitorCode);

        Visitor visitor = visitorRepository.findByVisitorCode(visitorCode)
                .orElseThrow(() -> new ResourceNotFoundException("Visitor not found with code: " + visitorCode));

        if (visitor.getIsDeleted()) {
            throw new ResourceNotFoundException("Visitor not found with code: " + visitorCode);
        }

        return buildVisitorResponse(visitor);
    }

    @Override
    @Transactional(readOnly = true)
    public Response<VisitorResponse> getVisitorByGatePass(String gatePassNumber) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] Fetching visitor by gate pass: gatePassNumber={}", correlationId, gatePassNumber);

        Visitor visitor = visitorRepository.findByGatePassNumber(gatePassNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Visitor not found with gate pass: " + gatePassNumber));

        if (visitor.getIsDeleted()) {
            throw new ResourceNotFoundException("Visitor not found with gate pass: " + gatePassNumber);
        }

        return buildVisitorResponse(visitor);
    }

    @Override
    @Transactional(readOnly = true)
    public Response<PaginatedResponse<VisitorResponse>> getVisitorsBySociety(UUID societyId, int pageNo, int pageSize) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] Fetching visitors for society: societyId={}, pageNo={}, pageSize={}",
                   correlationId, societyId, pageNo, pageSize);

        Pageable pageable = PageRequest.of(pageNo - 1, pageSize, Sort.by("expectedArrivalTime").descending());
        Page<Visitor> visitors = visitorRepository.findBySocietyIdAndIsDeletedFalse(societyId, pageable);

        List<VisitorResponse> visitorResponses = visitors.getContent().stream()
                .map(this::toVisitorResponse)
                .collect(Collectors.toList());

        PaginatedResponse<VisitorResponse> paginatedResponse = new PaginatedResponse<>(
                visitorResponses,
                visitors.getTotalElements(),
                visitors.getTotalPages(),
                visitors.getNumber() + 1,
                visitors.getSize()
        );

        Response<PaginatedResponse<VisitorResponse>> response = new Response<>();
        response.setStatus(Constants.SUCCESS_CODE);
        response.setMessage(Constants.RETRIVED_SUCCESS_MESSAGE);
        response.setData(paginatedResponse);

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public Response<PaginatedResponse<VisitorResponse>> getVisitorsByHost(UUID hostId, int pageNo, int pageSize) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] Fetching visitors for host: hostId={}, pageNo={}, pageSize={}",
                   correlationId, hostId, pageNo, pageSize);

        Pageable pageable = PageRequest.of(pageNo - 1, pageSize, Sort.by("expectedArrivalTime").descending());
        Page<Visitor> visitors = visitorRepository.findByHostIdAndIsDeletedFalse(hostId, pageable);

        List<VisitorResponse> visitorResponses = visitors.getContent().stream()
                .map(this::toVisitorResponse)
                .collect(Collectors.toList());

        PaginatedResponse<VisitorResponse> paginatedResponse = new PaginatedResponse<>(
                visitorResponses,
                visitors.getTotalElements(),
                visitors.getTotalPages(),
                visitors.getNumber() + 1,
                visitors.getSize()
        );

        Response<PaginatedResponse<VisitorResponse>> response = new Response<>();
        response.setStatus(Constants.SUCCESS_CODE);
        response.setMessage(Constants.RETRIVED_SUCCESS_MESSAGE);
        response.setData(paginatedResponse);

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public Response<PaginatedResponse<VisitorResponse>> getVisitorsByFlat(UUID flatId, int pageNo, int pageSize) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] Fetching visitors for flat: flatId={}, pageNo={}, pageSize={}",
                   correlationId, flatId, pageNo, pageSize);

        Pageable pageable = PageRequest.of(pageNo - 1, pageSize, Sort.by("expectedArrivalTime").descending());
        Page<Visitor> visitors = visitorRepository.findByFlatIdAndIsDeletedFalse(flatId, pageable);

        List<VisitorResponse> visitorResponses = visitors.getContent().stream()
                .map(this::toVisitorResponse)
                .collect(Collectors.toList());

        PaginatedResponse<VisitorResponse> paginatedResponse = new PaginatedResponse<>(
                visitorResponses,
                visitors.getTotalElements(),
                visitors.getTotalPages(),
                visitors.getNumber() + 1,
                visitors.getSize()
        );

        Response<PaginatedResponse<VisitorResponse>> response = new Response<>();
        response.setStatus(Constants.SUCCESS_CODE);
        response.setMessage(Constants.RETRIVED_SUCCESS_MESSAGE);
        response.setData(paginatedResponse);

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public Response<PaginatedResponse<VisitorResponse>> getFilteredVisitors(VisitorFilterRequest request) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] Fetching filtered visitors: societyId={}, status={}, visitorType={}",
                   correlationId, request.societyId(), request.status(), request.visitorType());

        Pageable pageable = PageRequest.of(request.pageNo() - 1, request.pageSize(), 
                                          Sort.by("expectedArrivalTime").descending());

        Page<Visitor> visitors = visitorRepository.findBySocietyIdWithFilters(
                request.societyId(),
                request.status(),
                request.visitorType(),
                request.flatId(),
                request.hostId(),
                request.searchTerm(),
                pageable);

        List<VisitorResponse> visitorResponses = visitors.getContent().stream()
                .map(this::toVisitorResponse)
                .collect(Collectors.toList());

        PaginatedResponse<VisitorResponse> paginatedResponse = new PaginatedResponse<>(
                visitorResponses,
                visitors.getTotalElements(),
                visitors.getTotalPages(),
                visitors.getNumber() + 1,
                visitors.getSize()
        );

        Response<PaginatedResponse<VisitorResponse>> response = new Response<>();
        response.setStatus(Constants.SUCCESS_CODE);
        response.setMessage(Constants.RETRIVED_SUCCESS_MESSAGE);
        response.setData(paginatedResponse);

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public Response<List<VisitorResponse>> getCurrentlyCheckedInVisitors(UUID societyId) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] Fetching currently checked-in visitors: societyId={}", correlationId, societyId);

        List<Visitor> visitors = visitorRepository.findCurrentlyCheckedInVisitors(societyId);

        List<VisitorResponse> visitorResponses = visitors.stream()
                .map(this::toVisitorResponse)
                .collect(Collectors.toList());

        Response<List<VisitorResponse>> response = new Response<>();
        response.setStatus(Constants.SUCCESS_CODE);
        response.setMessage(Constants.RETRIVED_SUCCESS_MESSAGE);
        response.setData(visitorResponses);

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public Response<List<VisitorResponse>> getTodayExpectedVisitors(UUID societyId) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] Fetching today's expected visitors: societyId={}", correlationId, societyId);

        List<Visitor> visitors = visitorRepository.findTodayExpectedVisitors(societyId);

        List<VisitorResponse> visitorResponses = visitors.stream()
                .map(this::toVisitorResponse)
                .collect(Collectors.toList());

        Response<List<VisitorResponse>> response = new Response<>();
        response.setStatus(Constants.SUCCESS_CODE);
        response.setMessage(Constants.RETRIVED_SUCCESS_MESSAGE);
        response.setData(visitorResponses);

        return response;
    }

    @Override
    @Transactional
    public Response<String> approveVisitor(UUID visitorId, UUID approvedBy) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] Approving visitor: visitorId={}, approvedBy={}", correlationId, visitorId, approvedBy);

        Visitor visitor = visitorRepository.findById(visitorId)
                .orElseThrow(() -> new ResourceNotFoundException("Visitor not found with id: " + visitorId));

        if (visitor.getStatus() != VisitorStatus.PENDING) {
            throw new BusinessException("INVALID_STATUS", 
                    "Only PENDING visitors can be approved. Current status: " + visitor.getStatus());
        }

        visitor.setStatus(VisitorStatus.APPROVED);
        visitorRepository.save(visitor);

        Response<String> response = new Response<>();
        response.setStatus(Constants.SUCCESS_CODE);
        response.setMessage("Visitor approved successfully");
        response.setData(visitorId.toString());

        LOGGER.info("[{}] Visitor approved successfully: visitorId={}", correlationId, visitorId);
        return response;
    }

    @Override
    @Transactional
    public Response<String> rejectVisitor(UUID visitorId, String rejectionReason, UUID rejectedBy) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] Rejecting visitor: visitorId={}, rejectedBy={}", correlationId, visitorId, rejectedBy);

        Visitor visitor = visitorRepository.findById(visitorId)
                .orElseThrow(() -> new ResourceNotFoundException("Visitor not found with id: " + visitorId));

        if (visitor.getStatus() != VisitorStatus.PENDING) {
            throw new BusinessException("INVALID_STATUS", 
                    "Only PENDING visitors can be rejected. Current status: " + visitor.getStatus());
        }

        visitor.setStatus(VisitorStatus.REJECTED);
        visitor.setRejectionReason(rejectionReason);
        visitorRepository.save(visitor);

        Response<String> response = new Response<>();
        response.setStatus(Constants.SUCCESS_CODE);
        response.setMessage("Visitor rejected successfully");
        response.setData(visitorId.toString());

        LOGGER.info("[{}] Visitor rejected successfully: visitorId={}", correlationId, visitorId);
        return response;
    }

    @Override
    @Transactional
    public Response<String> checkInVisitor(UUID visitorId, UUID checkedInBy) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] Checking in visitor: visitorId={}, checkedInBy={}", correlationId, visitorId, checkedInBy);

        Visitor visitor = visitorRepository.findById(visitorId)
                .orElseThrow(() -> new ResourceNotFoundException("Visitor not found with id: " + visitorId));

        if (visitor.getStatus() != VisitorStatus.APPROVED && visitor.getStatus() != VisitorStatus.PENDING) {
            throw new BusinessException("INVALID_STATUS", 
                    "Only APPROVED or PENDING visitors can check in. Current status: " + visitor.getStatus());
        }

        if (visitor.getActualArrivalTime() != null) {
            throw new BusinessException("ALREADY_CHECKED_IN", "Visitor is already checked in");
        }

        visitor.setStatus(VisitorStatus.CHECKED_IN);
        visitor.setActualArrivalTime(LocalDateTime.now());
        visitor.setCheckedInBy(checkedInBy);
        visitorRepository.save(visitor);

        Response<String> response = new Response<>();
        response.setStatus(Constants.SUCCESS_CODE);
        response.setMessage("Visitor checked in successfully");
        response.setData(visitorId.toString());

        LOGGER.info("[{}] Visitor checked in successfully: visitorId={}", correlationId, visitorId);
        return response;
    }

    @Override
    @Transactional
    public Response<String> checkOutVisitor(UUID visitorId, UUID checkedOutBy) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] Checking out visitor: visitorId={}, checkedOutBy={}", correlationId, visitorId, checkedOutBy);

        Visitor visitor = visitorRepository.findById(visitorId)
                .orElseThrow(() -> new ResourceNotFoundException("Visitor not found with id: " + visitorId));

        if (visitor.getStatus() != VisitorStatus.CHECKED_IN) {
            throw new BusinessException("INVALID_STATUS", 
                    "Only CHECKED_IN visitors can check out. Current status: " + visitor.getStatus());
        }

        if (visitor.getActualDepartureTime() != null) {
            throw new BusinessException("ALREADY_CHECKED_OUT", "Visitor is already checked out");
        }

        visitor.setStatus(VisitorStatus.CHECKED_OUT);
        visitor.setActualDepartureTime(LocalDateTime.now());
        visitor.setCheckedOutBy(checkedOutBy);
        visitorRepository.save(visitor);

        Response<String> response = new Response<>();
        response.setStatus(Constants.SUCCESS_CODE);
        response.setMessage("Visitor checked out successfully");
        response.setData(visitorId.toString());

        LOGGER.info("[{}] Visitor checked out successfully: visitorId={}", correlationId, visitorId);
        return response;
    }

    @Override
    @Transactional
    public Response<String> cancelVisitor(UUID visitorId, UUID cancelledBy) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] Cancelling visitor: visitorId={}, cancelledBy={}", correlationId, visitorId, cancelledBy);

        Visitor visitor = visitorRepository.findById(visitorId)
                .orElseThrow(() -> new ResourceNotFoundException("Visitor not found with id: " + visitorId));

        if (visitor.getStatus() == VisitorStatus.CHECKED_IN || visitor.getStatus() == VisitorStatus.CHECKED_OUT) {
            throw new BusinessException("INVALID_STATUS", 
                    "Cannot cancel visitor that is already checked in or checked out");
        }

        visitor.setStatus(VisitorStatus.CANCELLED);
        visitorRepository.save(visitor);

        Response<String> response = new Response<>();
        response.setStatus(Constants.SUCCESS_CODE);
        response.setMessage("Visitor cancelled successfully");
        response.setData(visitorId.toString());

        LOGGER.info("[{}] Visitor cancelled successfully: visitorId={}", correlationId, visitorId);
        return response;
    }

    @Override
    @Transactional
    public Response<String> deleteVisitor(UUID visitorId, UUID deletedBy) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] Deleting visitor: visitorId={}, deletedBy={}", correlationId, visitorId, deletedBy);

        Visitor visitor = visitorRepository.findById(visitorId)
                .orElseThrow(() -> new ResourceNotFoundException("Visitor not found with id: " + visitorId));

        visitor.setIsDeleted(true);
        visitorRepository.save(visitor);

        Response<String> response = new Response<>();
        response.setStatus(Constants.SUCCESS_CODE);
        response.setMessage("Visitor deleted successfully");
        response.setData(visitorId.toString());

        LOGGER.info("[{}] Visitor deleted successfully: visitorId={}", correlationId, visitorId);
        return response;
    }

    // Helper methods
    private String generateVisitorCode() {
        String prefix = "VIS";
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String random = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return prefix + "-" + timestamp + "-" + random;
    }

    private String generateGatePassNumber() {
        String prefix = "GP";
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return prefix + "-" + timestamp + "-" + random;
    }


    private Response<VisitorResponse> buildVisitorResponse(Visitor visitor) {
        Response<VisitorResponse> response = new Response<>();
        response.setStatus(Constants.SUCCESS_CODE);
        response.setMessage(Constants.RETRIVED_SUCCESS_MESSAGE);
        response.setData(toVisitorResponse(visitor));
        return response;
    }

    private VisitorResponse toVisitorResponse(Visitor visitor) {
        return new VisitorResponse(
                visitor.getVisitorId(),
                visitor.getVisitorCode(),
                visitor.getVisitorName(),
                visitor.getPhoneNumber(),
                visitor.getEmail(),
                visitor.getIdType(),
                visitor.getIdNumber(),
                visitor.getIdProofUrl(),
                visitor.getPhotoUrl(),
                visitor.getVisitorType(),
                visitor.getStatus(),
                visitor.getSocietyId(),
                visitor.getFlatId(),
                visitor.getHostId(),
                "Resident", // TODO: Fetch from Resident/RBAC service
                visitor.getPurpose(),
                visitor.getExpectedArrivalTime(),
                visitor.getExpectedDepartureTime(),
                visitor.getActualArrivalTime(),
                visitor.getActualDepartureTime(),
                visitor.getVehicleNumber(),
                visitor.getVehicleType(),
                visitor.getNumberOfVisitors(),
                visitor.getIsPreApproved(),
                visitor.getIsRecurring(),
                visitor.getQrCode(),
                visitor.getGatePassNumber(),
                visitor.getCheckedInBy(),
                visitor.getCheckedInBy() != null ? "Security" : null, // TODO: Fetch from RBAC
                visitor.getCheckedOutBy(),
                visitor.getCheckedOutBy() != null ? "Security" : null, // TODO: Fetch from RBAC
                visitor.getRemarks(),
                visitor.getRejectionReason(),
                visitor.getCreatedAt(),
                visitor.getUpdatedAt()
        );
    }
}


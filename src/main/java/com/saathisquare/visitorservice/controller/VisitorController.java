package com.saathisquare.visitorservice.controller;

import com.saathisquare.visitorservice.dto.request.CreateVisitorRequest;
import com.saathisquare.visitorservice.dto.request.UpdateVisitorRequest;
import com.saathisquare.visitorservice.dto.request.VisitorFilterRequest;
import com.saathisquare.visitorservice.dto.response.PaginatedResponse;
import com.saathisquare.visitorservice.dto.response.VisitorResponse;
import com.saathisquare.visitorservice.service.VisitorService;
import com.saathisquare.visitorservice.util.Response;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/visitors")
@RequiredArgsConstructor
public class VisitorController {

    private static final Logger LOGGER = LoggerFactory.getLogger(VisitorController.class);
    private final VisitorService visitorService;

    @PostMapping
    public ResponseEntity<Response<VisitorResponse>> createVisitor(
            @RequestBody @Valid CreateVisitorRequest request,
            @RequestHeader("X-User-Id") String userIdHeader) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] POST /api/visitors - userId={}", correlationId, userIdHeader);
        
        UUID userId = UUID.fromString(userIdHeader);
        Response<VisitorResponse> response = visitorService.createVisitor(request, userId, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{visitorId}")
    public ResponseEntity<Response<VisitorResponse>> updateVisitor(
            @PathVariable UUID visitorId,
            @RequestBody @Valid UpdateVisitorRequest request,
            @RequestHeader("X-User-Id") String userIdHeader) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] PUT /api/visitors/{} - userId={}", correlationId, visitorId, userIdHeader);
        
        UUID userId = UUID.fromString(userIdHeader);
        Response<VisitorResponse> response = visitorService.updateVisitor(visitorId, request, userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{visitorId}")
    public ResponseEntity<Response<VisitorResponse>> getVisitorById(@PathVariable UUID visitorId) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] GET /api/visitors/{}", correlationId, visitorId);
        
        Response<VisitorResponse> response = visitorService.getVisitorById(visitorId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/code/{visitorCode}")
    public ResponseEntity<Response<VisitorResponse>> getVisitorByCode(@PathVariable String visitorCode) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] GET /api/visitors/code/{}", correlationId, visitorCode);
        
        Response<VisitorResponse> response = visitorService.getVisitorByCode(visitorCode);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/gate-pass/{gatePassNumber}")
    public ResponseEntity<Response<VisitorResponse>> getVisitorByGatePass(@PathVariable String gatePassNumber) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] GET /api/visitors/gate-pass/{}", correlationId, gatePassNumber);
        
        Response<VisitorResponse> response = visitorService.getVisitorByGatePass(gatePassNumber);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/society/{societyId}")
    public ResponseEntity<Response<PaginatedResponse<VisitorResponse>>> getVisitorsBySociety(
            @PathVariable UUID societyId,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] GET /api/visitors/society/{} - pageNo={}, pageSize={}", 
                   correlationId, societyId, pageNo, pageSize);
        
        Response<PaginatedResponse<VisitorResponse>> response = 
                visitorService.getVisitorsBySociety(societyId, pageNo, pageSize);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/host/{hostId}")
    public ResponseEntity<Response<PaginatedResponse<VisitorResponse>>> getVisitorsByHost(
            @PathVariable UUID hostId,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] GET /api/visitors/host/{} - pageNo={}, pageSize={}", 
                   correlationId, hostId, pageNo, pageSize);
        
        Response<PaginatedResponse<VisitorResponse>> response = 
                visitorService.getVisitorsByHost(hostId, pageNo, pageSize);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/flat/{flatId}")
    public ResponseEntity<Response<PaginatedResponse<VisitorResponse>>> getVisitorsByFlat(
            @PathVariable UUID flatId,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] GET /api/visitors/flat/{} - pageNo={}, pageSize={}", 
                   correlationId, flatId, pageNo, pageSize);
        
        Response<PaginatedResponse<VisitorResponse>> response = 
                visitorService.getVisitorsByFlat(flatId, pageNo, pageSize);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/filter")
    public ResponseEntity<Response<PaginatedResponse<VisitorResponse>>> getFilteredVisitors(
            @RequestBody VisitorFilterRequest request) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] POST /api/visitors/filter - societyId={}", correlationId, request.societyId());
        
        Response<PaginatedResponse<VisitorResponse>> response = 
                visitorService.getFilteredVisitors(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/society/{societyId}/checked-in")
    public ResponseEntity<Response<List<VisitorResponse>>> getCurrentlyCheckedInVisitors(
            @PathVariable UUID societyId) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] GET /api/visitors/society/{}/checked-in", correlationId, societyId);
        
        Response<List<VisitorResponse>> response = 
                visitorService.getCurrentlyCheckedInVisitors(societyId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/society/{societyId}/today-expected")
    public ResponseEntity<Response<List<VisitorResponse>>> getTodayExpectedVisitors(
            @PathVariable UUID societyId) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] GET /api/visitors/society/{}/today-expected", correlationId, societyId);
        
        Response<List<VisitorResponse>> response = 
                visitorService.getTodayExpectedVisitors(societyId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{visitorId}/approve")
    public ResponseEntity<Response<String>> approveVisitor(
            @PathVariable UUID visitorId,
            @RequestHeader("X-User-Id") String userIdHeader) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] PUT /api/visitors/{}/approve - userId={}", correlationId, visitorId, userIdHeader);
        
        UUID userId = UUID.fromString(userIdHeader);
        Response<String> response = visitorService.approveVisitor(visitorId, userId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{visitorId}/reject")
    public ResponseEntity<Response<String>> rejectVisitor(
            @PathVariable UUID visitorId,
            @RequestParam(required = false) String rejectionReason,
            @RequestHeader("X-User-Id") String userIdHeader) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] PUT /api/visitors/{}/reject - userId={}", correlationId, visitorId, userIdHeader);
        
        UUID userId = UUID.fromString(userIdHeader);
        Response<String> response = visitorService.rejectVisitor(visitorId, rejectionReason, userId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{visitorId}/check-in")
    public ResponseEntity<Response<String>> checkInVisitor(
            @PathVariable UUID visitorId,
            @RequestHeader("X-User-Id") String userIdHeader) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] PUT /api/visitors/{}/check-in - userId={}", correlationId, visitorId, userIdHeader);
        
        UUID userId = UUID.fromString(userIdHeader);
        Response<String> response = visitorService.checkInVisitor(visitorId, userId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{visitorId}/check-out")
    public ResponseEntity<Response<String>> checkOutVisitor(
            @PathVariable UUID visitorId,
            @RequestHeader("X-User-Id") String userIdHeader) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] PUT /api/visitors/{}/check-out - userId={}", correlationId, visitorId, userIdHeader);
        
        UUID userId = UUID.fromString(userIdHeader);
        Response<String> response = visitorService.checkOutVisitor(visitorId, userId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{visitorId}/cancel")
    public ResponseEntity<Response<String>> cancelVisitor(
            @PathVariable UUID visitorId,
            @RequestHeader("X-User-Id") String userIdHeader) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] PUT /api/visitors/{}/cancel - userId={}", correlationId, visitorId, userIdHeader);
        
        UUID userId = UUID.fromString(userIdHeader);
        Response<String> response = visitorService.cancelVisitor(visitorId, userId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{visitorId}")
    public ResponseEntity<Response<String>> deleteVisitor(
            @PathVariable UUID visitorId,
            @RequestHeader("X-User-Id") String userIdHeader) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] DELETE /api/visitors/{} - userId={}", correlationId, visitorId, userIdHeader);
        
        UUID userId = UUID.fromString(userIdHeader);
        Response<String> response = visitorService.deleteVisitor(visitorId, userId);
        return ResponseEntity.ok(response);
    }
}


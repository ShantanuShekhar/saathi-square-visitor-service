//package com.saathisquare.visitorservice.service.impl;
//
//import com.saathisquare.visitorservice.client.RbacClient;
//import com.saathisquare.visitorservice.client.SocietyClient;
//import com.saathisquare.visitorservice.dto.request.CreateVisitorRequest;
//import com.saathisquare.visitorservice.dto.request.UpdateVisitorRequest;
//import com.saathisquare.visitorservice.dto.request.VisitorFilterRequest;
//import com.saathisquare.visitorservice.dto.response.VisitorResponse;
//import com.saathisquare.visitorservice.enums.VisitorStatus;
//import com.saathisquare.visitorservice.enums.VisitorType;
//import com.saathisquare.visitorservice.exception.BusinessException;
//import com.saathisquare.visitorservice.exception.ResourceNotFoundException;
//import com.saathisquare.visitorservice.model.Visitor;
//import com.saathisquare.visitorservice.repository.VisitorRepository;
//import com.saathisquare.visitorservice.util.Constants;
//import com.saathisquare.visitorservice.util.Response;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.PageImpl;
//import org.springframework.data.domain.PageRequest;
//import org.springframework.http.ResponseEntity;
//
//import java.time.LocalDateTime;
//import java.util.*;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.*;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//@DisplayName("Visitor Service Unit Tests")
//class VisitorServiceImplTest {
//
//    @Mock
//    private VisitorRepository visitorRepository;
//
//    @Mock
//    private RbacClient rbacClient;
//
//    @Mock
//    private SocietyClient societyClient;
//
//    @InjectMocks
//    private VisitorServiceImpl visitorService;
//
//    private UUID testHostId;
//    private UUID testSocietyId;
//    private UUID testVisitorId;
//    private UUID testFlatId;
//
//    @BeforeEach
//    void setUp() {
//        testHostId = UUID.randomUUID();
//        testSocietyId = UUID.randomUUID();
//        testVisitorId = UUID.randomUUID();
//        testFlatId = UUID.randomUUID();
//    }
//
//    @Test
//    @DisplayName("Should create visitor successfully")
//    void testCreateVisitor_Success() {
//        // Arrange
//        CreateVisitorRequest request = new CreateVisitorRequest(
//                "John Doe", "1234567890", "john@example.com",
//                "AADHAR", "1234-5678-9012", null, null,
//                VisitorType.GUEST, testSocietyId, testFlatId,
//                "Meeting", LocalDateTime.now().plusHours(1),
//                null, null, null, 1, false, false
//        );
//
//        Visitor savedVisitor = createTestVisitor();
//
//        when(societyClient.getSocietyById(anyString(), anyString()))
//                .thenReturn(ResponseEntity.ok(createSuccessResponse()));
//        when(visitorRepository.findByVisitorCode(anyString())).thenReturn(Optional.empty());
//        when(visitorRepository.findByGatePassNumber(anyString())).thenReturn(Optional.empty());
//        when(visitorRepository.save(any(Visitor.class))).thenReturn(savedVisitor);
//
//        // Act
//        Response<VisitorResponse> response = visitorService.createVisitor(request, testHostId, testHostId);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(Constants.SUCCESS_CODE, response.getStatus());
//        assertNotNull(response.getData());
//        verify(visitorRepository, times(1)).save(any(Visitor.class));
//    }
//
//    @Test
//    @DisplayName("Should throw BusinessException when society validation fails")
//    void testCreateVisitor_InvalidSociety() {
//        // Arrange
//        CreateVisitorRequest request = new CreateVisitorRequest(
//                "John Doe", "1234567890", null,
//                null, null, null, null,
//                VisitorType.GUEST, testSocietyId, testFlatId,
//                "Meeting", LocalDateTime.now().plusHours(1),
//                null, null, null, 1, false, false
//        );
//
//        when(societyClient.getSocietyById(anyString(), anyString()))
//                .thenReturn(ResponseEntity.ok(createErrorResponse()));
//
//        // Act & Assert
//        assertThrows(BusinessException.class, () -> {
//            visitorService.createVisitor(request, testHostId, testHostId);
//        });
//    }
//
//    @Test
//    @DisplayName("Should update visitor successfully")
//    void testUpdateVisitor_Success() {
//        // Arrange
//        UpdateVisitorRequest request = new UpdateVisitorRequest(
//                "Jane Doe", "9876543210", "jane@example.com",
//                null, null, null, null,
//                VisitorType.FAMILY, "Updated purpose",
//                LocalDateTime.now().plusHours(2), null,
//                null, null, 2
//        );
//
//        Visitor existingVisitor = createTestVisitor();
//        Visitor updatedVisitor = createTestVisitor();
//        updatedVisitor.setVisitorName("Jane Doe");
//
//        when(visitorRepository.findById(testVisitorId)).thenReturn(Optional.of(existingVisitor));
//        when(visitorRepository.save(any(Visitor.class))).thenReturn(updatedVisitor);
//
//        // Act
//        Response<VisitorResponse> response = visitorService.updateVisitor(testVisitorId, request, testHostId);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(Constants.SUCCESS_CODE, response.getStatus());
//        verify(visitorRepository, times(1)).save(any(Visitor.class));
//    }
//
//    @Test
//    @DisplayName("Should throw ResourceNotFoundException when visitor not found")
//    void testUpdateVisitor_NotFound() {
//        // Arrange
//        UpdateVisitorRequest request = new UpdateVisitorRequest(
//                "Jane Doe", null, null, null, null, null, null,
//                null, null, null, null, null, null, null
//        );
//
//        when(visitorRepository.findById(testVisitorId)).thenReturn(Optional.empty());
//
//        // Act & Assert
//        assertThrows(ResourceNotFoundException.class, () -> {
//            visitorService.updateVisitor(testVisitorId, request, testHostId);
//        });
//    }
//
//    @Test
//    @DisplayName("Should get visitor by ID successfully")
//    void testGetVisitorById_Success() {
//        // Arrange
//        Visitor visitor = createTestVisitor();
//        when(visitorRepository.findById(testVisitorId)).thenReturn(Optional.of(visitor));
//
//        // Act
//        Response<VisitorResponse> response = visitorService.getVisitorById(testVisitorId);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(Constants.SUCCESS_CODE, response.getStatus());
//        assertNotNull(response.getData());
//    }
//
//    @Test
//    @DisplayName("Should approve visitor successfully")
//    void testApproveVisitor_Success() {
//        // Arrange
//        Visitor visitor = createTestVisitor();
//        visitor.setStatus(VisitorStatus.PENDING);
//
//        when(visitorRepository.findById(testVisitorId)).thenReturn(Optional.of(visitor));
//        when(visitorRepository.save(any(Visitor.class))).thenReturn(visitor);
//
//        // Act
//        Response<VisitorResponse> response = visitorService.approveVisitor(testVisitorId, testHostId);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(Constants.SUCCESS_CODE, response.getStatus());
//        verify(visitorRepository, times(1)).save(any(Visitor.class));
//    }
//
//    @Test
//    @DisplayName("Should check in visitor successfully")
//    void testCheckInVisitor_Success() {
//        // Arrange
//        Visitor visitor = createTestVisitor();
//        visitor.setStatus(VisitorStatus.APPROVED);
//
//        when(visitorRepository.findById(testVisitorId)).thenReturn(Optional.of(visitor));
//        when(visitorRepository.save(any(Visitor.class))).thenReturn(visitor);
//
//        // Act
//        Response<VisitorResponse> response = visitorService.checkInVisitor(testVisitorId, testHostId);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(Constants.SUCCESS_CODE, response.getStatus());
//        verify(visitorRepository, times(1)).save(any(Visitor.class));
//    }
//
//    @Test
//    @DisplayName("Should check out visitor successfully")
//    void testCheckOutVisitor_Success() {
//        // Arrange
//        Visitor visitor = createTestVisitor();
//        visitor.setStatus(VisitorStatus.CHECKED_IN);
//        visitor.setActualArrivalTime(LocalDateTime.now().minusHours(1));
//
//        when(visitorRepository.findById(testVisitorId)).thenReturn(Optional.of(visitor));
//        when(visitorRepository.save(any(Visitor.class))).thenReturn(visitor);
//
//        // Act
//        Response<VisitorResponse> response = visitorService.checkOutVisitor(testVisitorId, testHostId);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(Constants.SUCCESS_CODE, response.getStatus());
//        verify(visitorRepository, times(1)).save(any(Visitor.class));
//    }
//
//    // Helper methods
//    private Visitor createTestVisitor() {
//        Visitor visitor = new Visitor();
//        visitor.setVisitorId(testVisitorId);
//        visitor.setVisitorCode("VIS-" + System.currentTimeMillis());
//        visitor.setVisitorName("John Doe");
//        visitor.setPhoneNumber("1234567890");
//        visitor.setEmail("john@example.com");
//        visitor.setVisitorType(VisitorType.GUEST);
//        visitor.setStatus(VisitorStatus.PENDING);
//        visitor.setSocietyId(testSocietyId);
//        visitor.setFlatId(testFlatId);
//        visitor.setHostId(testHostId);
//        visitor.setPurpose("Meeting");
//        visitor.setExpectedArrivalTime(LocalDateTime.now().plusHours(1));
//        visitor.setNumberOfVisitors(1);
//        visitor.setIsPreApproved(false);
//        visitor.setIsDeleted(false);
//        visitor.setCreatedAt(LocalDateTime.now());
//        return visitor;
//    }
//
//    private Response<com.saathisquare.visitorservice.dto.response.SocietyResponse> createSuccessResponse() {
//        Response<com.saathisquare.visitorservice.dto.response.SocietyResponse> response = new Response<>();
//        response.setStatus(Constants.SUCCESS_CODE);
//        response.setMessage("Success");
//        response.setData(new com.saathisquare.visitorservice.dto.response.SocietyResponse(
//                testSocietyId, "Test Society", "123 Main St", "City", "State", "123456", "India"));
//        return response;
//    }
//
//    private Response<com.saathisquare.visitorservice.dto.response.SocietyResponse> createErrorResponse() {
//        Response<com.saathisquare.visitorservice.dto.response.SocietyResponse> response = new Response<>();
//        response.setStatus(Constants.VALIDATION_ERROR_API_CODE);
//        response.setMessage("Society not found");
//        response.setData(null);
//        return response;
//    }
//}
//

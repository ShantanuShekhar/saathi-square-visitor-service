//package com.saathisquare.visitorservice.controller;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.saathisquare.visitorservice.dto.request.CreateVisitorRequest;
//import com.saathisquare.visitorservice.dto.request.UpdateVisitorRequest;
//import com.saathisquare.visitorservice.dto.response.VisitorResponse;
//import com.saathisquare.visitorservice.enums.VisitorStatus;
//import com.saathisquare.visitorservice.enums.VisitorType;
//import com.saathisquare.visitorservice.exception.GlobalExceptionHandler;
//import com.saathisquare.visitorservice.filter.JwtAuthenticationFilter;
//import com.saathisquare.visitorservice.service.VisitorService;
//import com.saathisquare.visitorservice.util.Constants;
//import com.saathisquare.visitorservice.util.Response;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
//import org.springframework.boot.test.mock.mockito.MockBean;
//import org.springframework.http.MediaType;
//import org.springframework.security.test.context.support.WithMockUser;
//import org.springframework.test.context.ContextConfiguration;
//import org.springframework.test.web.servlet.MockMvc;
//
//import java.time.LocalDateTime;
//import java.util.UUID;
//
//import static org.mockito.ArgumentMatchers.*;
//import static org.mockito.Mockito.when;
//import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//
//@WebMvcTest(VisitorController.class)
//@ContextConfiguration(classes = {VisitorController.class, GlobalExceptionHandler.class})
//@DisplayName("Visitor Controller Integration Tests")
//class VisitorControllerTest {
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    @MockBean
//    private VisitorService visitorService;
//
//    @MockBean
//    private JwtAuthenticationFilter jwtAuthenticationFilter;
//
//    @Autowired
//    private ObjectMapper objectMapper;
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
//    @DisplayName("Should create visitor successfully - 201 Created")
//    @WithMockUser(roles = "USER")
//    void testCreateVisitor_Success() throws Exception {
//        // Arrange
//        CreateVisitorRequest request = new CreateVisitorRequest(
//                "John Doe", "1234567890", "john@example.com",
//                "AADHAR", "1234-5678-9012", null, null,
//                VisitorType.GUEST, testSocietyId, testFlatId,
//                "Meeting", LocalDateTime.now().plusHours(1),
//                null, null, null, 1, false, false
//        );
//
//        VisitorResponse visitorResponse = new VisitorResponse(
//                testVisitorId, "VIS-123456", "John Doe",
//                "1234567890", "john@example.com", "AADHAR", "1234-5678-9012",
//                null, null, VisitorType.GUEST, VisitorStatus.PENDING,
//                testSocietyId, testFlatId, testHostId, null, testHostId,
//                "Meeting", LocalDateTime.now().plusHours(1), null,
//                null, null, null, null, 1,
//                false, false, null, "GP-123456",
//                null, null, null, null,
//                LocalDateTime.now(), null
//        );
//
//        Response<VisitorResponse> serviceResponse = new Response<>();
//        serviceResponse.setStatus(Constants.SUCCESS_CODE);
//        serviceResponse.setMessage("Visitor created successfully");
//        serviceResponse.setData(visitorResponse);
//
//        when(visitorService.createVisitor(any(CreateVisitorRequest.class), eq(testHostId), eq(testHostId)))
//                .thenReturn(serviceResponse);
//
//        // Act & Assert
//        mockMvc.perform(post("/api/visitors")
//                        .with(csrf())
//                        .header("X-User-Id", testHostId.toString())
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isCreated())
//                .andExpect(jsonPath("$.status").value(Constants.SUCCESS_CODE))
//                .andExpect(jsonPath("$.data.visitorName").value("John Doe"))
//                .andExpect(jsonPath("$.data.visitorCode").value("VIS-123456"));
//    }
//
//    @Test
//    @DisplayName("Should get visitor by ID successfully - 200 OK")
//    @WithMockUser(roles = "USER")
//    void testGetVisitorById_Success() throws Exception {
//        // Arrange
//        VisitorResponse visitorResponse = new VisitorResponse(
//                testVisitorId, "VIS-123456", "John Doe",
//                "1234567890", "john@example.com", null, null,
//                null, null, VisitorType.GUEST, VisitorStatus.PENDING,
//                testSocietyId, testFlatId, testHostId, null, testHostId,
//                "Meeting", LocalDateTime.now().plusHours(1), null,
//                null, null, null, null, 1,
//                false, false, null, null,
//                null, null, null, null,
//                LocalDateTime.now(), null
//        );
//
//        Response<VisitorResponse> serviceResponse = new Response<>();
//        serviceResponse.setStatus(Constants.SUCCESS_CODE);
//        serviceResponse.setMessage("Retrieved successfully");
//        serviceResponse.setData(visitorResponse);
//
//        when(visitorService.getVisitorById(testVisitorId)).thenReturn(serviceResponse);
//
//        // Act & Assert
//        mockMvc.perform(get("/api/visitors/{visitorId}", testVisitorId))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.status").value(Constants.SUCCESS_CODE))
//                .andExpect(jsonPath("$.data.visitorId").value(testVisitorId.toString()))
//                .andExpect(jsonPath("$.data.visitorName").value("John Doe"));
//    }
//
//    @Test
//    @DisplayName("Should approve visitor successfully - 200 OK")
//    @WithMockUser(roles = "GUARD")
//    void testApproveVisitor_Success() throws Exception {
//        // Arrange
//        VisitorResponse visitorResponse = new VisitorResponse(
//                testVisitorId, "VIS-123456", "John Doe",
//                "1234567890", null, null, null,
//                null, null, VisitorType.GUEST, VisitorStatus.APPROVED,
//                testSocietyId, testFlatId, testHostId, null, testHostId,
//                "Meeting", LocalDateTime.now().plusHours(1), null,
//                null, null, null, null, 1,
//                false, false, null, null,
//                null, null, null, null,
//                LocalDateTime.now(), null
//        );
//
//        Response<VisitorResponse> serviceResponse = new Response<>();
//        serviceResponse.setStatus(Constants.SUCCESS_CODE);
//        serviceResponse.setMessage("Visitor approved successfully");
//        serviceResponse.setData(visitorResponse);
//
//        when(visitorService.approveVisitor(testVisitorId)).thenReturn(serviceResponse);
//
//        // Act & Assert
//        mockMvc.perform(put("/api/visitors/{visitorId}/approve", testVisitorId)
//                        .with(csrf())
//                        .header("X-User-Id", testHostId.toString()))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.status").value(Constants.SUCCESS_CODE));
//    }
//
//    @Test
//    @DisplayName("Should check in visitor successfully - 200 OK")
//    @WithMockUser(roles = "GUARD")
//    void testCheckInVisitor_Success() throws Exception {
//        // Arrange
//        VisitorResponse visitorResponse = new VisitorResponse(
//                testVisitorId, "VIS-123456", "John Doe",
//                "1234567890", null, null, null,
//                null, null, VisitorType.GUEST, VisitorStatus.CHECKED_IN,
//                testSocietyId, testFlatId, testHostId, null, testHostId,
//                "Meeting", LocalDateTime.now().plusHours(1), null,
//                LocalDateTime.now(), null, null, null, 1,
//                false, false, null, null,
//                testHostId, null, null, null,
//                LocalDateTime.now(), null
//        );
//
//        Response<VisitorResponse> serviceResponse = new Response<>();
//        serviceResponse.setStatus(Constants.SUCCESS_CODE);
//        serviceResponse.setMessage("Visitor checked in successfully");
//        serviceResponse.setData(visitorResponse);
//
//        when(visitorService.checkInVisitor(testVisitorId)).thenReturn(serviceResponse);
//
//        // Act & Assert
//        mockMvc.perform(put("/api/visitors/{visitorId}/check-in", testVisitorId)
//                        .with(csrf())
//                        .header("X-User-Id", testHostId.toString()))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.status").value(Constants.SUCCESS_CODE));
//    }
//}
//

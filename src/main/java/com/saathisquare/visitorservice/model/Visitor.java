package com.saathisquare.visitorservice.model;

import com.saathisquare.visitorservice.enums.VisitorStatus;
import com.saathisquare.visitorservice.enums.VisitorType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "visitor")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Visitor {

    @Id
    @GeneratedValue
    @UuidGenerator(style = UuidGenerator.Style.RANDOM)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "visitor_id", nullable = false, updatable = false, columnDefinition = "VARCHAR(36)")
    private UUID visitorId;

    @Column(name = "visitor_code", unique = true, nullable = false, length = 50)
    private String visitorCode; // Auto-generated unique code (e.g., VIS-20250121-ABC123)

    @Column(name = "visitor_name", nullable = false, length = 100)
    private String visitorName;

    @Column(name = "phone_number", nullable = false, length = 20)
    private String phoneNumber;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "id_type", length = 50)
    private String idType; // AADHAR, PAN, DRIVING_LICENSE, PASSPORT

    @Column(name = "id_number", length = 50)
    private String idNumber;

    @Column(name = "id_proof_url", columnDefinition = "TEXT")
    private String idProofUrl; // URL of uploaded ID proof

    @Column(name = "photo_url", columnDefinition = "TEXT")
    private String photoUrl; // Visitor photo

    @Enumerated(EnumType.STRING)
    @Column(name = "visitor_type", nullable = false)
    private VisitorType visitorType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private VisitorStatus status = VisitorStatus.PENDING;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "society_id", nullable = false, columnDefinition = "VARCHAR(36)")
    private UUID societyId;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "flat_id", columnDefinition = "VARCHAR(36)")
    private UUID flatId;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "host_id", nullable = false, columnDefinition = "VARCHAR(36)")
    private UUID hostId; // Resident/User who invited the visitor

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "created_by", columnDefinition = "VARCHAR(36)")
    private UUID createdBy;

    @Column(name = "purpose", length = 200)
    private String purpose; // Purpose of visit

    @Column(name = "expected_arrival_time", nullable = false)
    private LocalDateTime expectedArrivalTime;

    @Column(name = "expected_departure_time")
    private LocalDateTime expectedDepartureTime;

    @Column(name = "actual_arrival_time")
    private LocalDateTime actualArrivalTime;

    @Column(name = "actual_departure_time")
    private LocalDateTime actualDepartureTime;

    @Column(name = "vehicle_number", length = 20)
    private String vehicleNumber;

    @Column(name = "vehicle_type", length = 50)
    private String vehicleType;

    @Column(name = "number_of_visitors")
    @Builder.Default
    private Integer numberOfVisitors = 1;

    @Column(name = "is_pre_approved", nullable = false)
    @Builder.Default
    private Boolean isPreApproved = false;

    @Column(name = "is_recurring", nullable = false)
    @Builder.Default
    private Boolean isRecurring = false;

    @Column(name = "qr_code", columnDefinition = "TEXT")
    private String qrCode; // QR code data

    @Column(name = "gate_pass_number", length = 50)
    private String gatePassNumber;

    @Column(name = "checked_in_by", columnDefinition = "VARCHAR(36)")
    private UUID checkedInBy; // Security guard/admin who checked in

    @Column(name = "checked_out_by", columnDefinition = "VARCHAR(36)")
    private UUID checkedOutBy; // Security guard/admin who checked out

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @Column(name = "is_deleted", nullable = false)
    @Builder.Default
    private Boolean isDeleted = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}


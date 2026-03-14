package com.example.booking

import jakarta.persistence.*
import java.time.OffsetDateTime

@Entity
@Table(
    name = "slot",
    uniqueConstraints = [
        // verhindert doppelte Slot-Erzeugung für denselben Provider zur gleichen Zeit
        UniqueConstraint(
            name = "uk_slot_provider_start_end",
            columnNames = ["provider_id", "start_at", "end_at"]
        )
    ],
    indexes = [
        Index(name = "ix_slot_provider_start", columnList = "provider_id,start_at")
    ]
)
class Slot(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(name = "provider_id", nullable = false)
    var providerId: Long,

    @Column(name = "service_id", nullable = false)
    var serviceId: Long,

    @Column(name = "start_at", nullable = false)
    var startAt: OffsetDateTime,

    @Column(name = "end_at", nullable = false)
    var endAt: OffsetDateTime,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: SlotStatus = SlotStatus.FREE,

    // optional, nur für schnelle Navigation (Booking hat das "echte" Unique über slot_id)
    @Column(name = "booking_id")
    var bookingId: Long? = null
)

enum class SlotStatus {
    FREE, BOOKED
}


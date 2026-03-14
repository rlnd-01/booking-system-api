package com.example.booking

import jakarta.persistence.*
import java.time.OffsetDateTime

@Entity
@Table(
    name = "booking",
    uniqueConstraints = [
        // DAS ist der Kern: DB verhindert Doppelbuchung desselben Slots
        UniqueConstraint(name = "uk_booking_slot_id", columnNames = ["slot_id"])
    ],
    indexes = [
        Index(name = "ix_booking_customer", columnList = "customer_id")
    ]
)
class Booking(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(name = "slot_id", nullable = false)
    var slotId: Long,

    @Column(name = "customer_id", nullable = false)
    var customerId: Long,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: BookingStatus = BookingStatus.CONFIRMED,

    @Column(name = "created_at", nullable = false)
    var createdAt: OffsetDateTime = OffsetDateTime.now()
)

enum class BookingStatus {
    CONFIRMED, CANCELLED
}

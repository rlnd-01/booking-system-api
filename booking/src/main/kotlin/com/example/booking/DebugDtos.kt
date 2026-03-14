package com.example.booking

import java.time.OffsetDateTime

data class CreateSlotRequest(
    val providerId: Long,
    val serviceId: Long,
    val startAt: OffsetDateTime,
    val endAt: OffsetDateTime
)

data class BookSlotRequest(
    val customerId: Long,
    val slotId: Long
)

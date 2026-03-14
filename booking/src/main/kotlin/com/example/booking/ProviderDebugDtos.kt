package com.example.booking

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

data class CreateProviderProfileRequest(
    val userId: Long,
    val displayName: String
)

data class CreateServiceOfferingRequest(
    val providerId: Long,
    val name: String,
    val durationMinutes: Int,
    val priceCents: Int
)

data class CreateAvailabilityRequest(
    val providerId: Long,
    val dayOfWeek: DayOfWeek,
    val startTime: LocalTime,
    val endTime: LocalTime
)

data class GenerateSlotsRequest(
    val providerId: Long,
    val date: LocalDate
)

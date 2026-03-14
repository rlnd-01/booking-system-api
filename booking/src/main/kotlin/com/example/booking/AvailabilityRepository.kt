package com.example.booking

import org.springframework.data.jpa.repository.JpaRepository
import java.time.DayOfWeek

interface AvailabilityRepository : JpaRepository<Availability, Long> {
    fun findAllByProviderIdAndDayOfWeek(providerId: Long, dayOfWeek: DayOfWeek): List<Availability>
}

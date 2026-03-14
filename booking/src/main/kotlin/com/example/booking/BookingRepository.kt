package com.example.booking

import org.springframework.data.jpa.repository.JpaRepository

interface BookingRepository : JpaRepository<Booking, Long> {
    fun existsBySlotId(slotId: Long): Boolean
    fun findAllByCustomerId(customerId: Long): List<Booking>
}

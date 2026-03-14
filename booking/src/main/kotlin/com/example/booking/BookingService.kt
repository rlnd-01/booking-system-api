package com.example.booking

import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class BookingService(
    private val slotRepository: SlotRepository,
    private val bookingRepository: BookingRepository
) {

    @Transactional
    fun bookSlot(customerId: Long, slotId: Long): Booking {

        // 1) Slot mit DB Lock holen
        val slot = slotRepository.findByIdForUpdate(slotId)
            ?: throw IllegalArgumentException("Slot not found: $slotId")

        // 2) Prüfen ob Slot frei ist
        if (slot.status != SlotStatus.FREE) {
            throw IllegalStateException("Slot is not free")
        }

        // 3) Booking erstellen
        try {
            val booking = bookingRepository.save(
                Booking(
                    slotId = slotId,
                    customerId = customerId
                )
            )

            // 4) Slot auf BOOKED setzen
            slot.status = SlotStatus.BOOKED
            slot.bookingId = booking.id
            slotRepository.save(slot)

            return booking

        } catch (e: DataIntegrityViolationException) {
            // Falls zwei gleichzeitig buchen
            throw IllegalStateException("Slot already booked")
        }
    }

    @Transactional
    fun cancelBooking(bookingId: Long): Booking {

        val booking = bookingRepository.findById(bookingId)
            .orElseThrow { IllegalArgumentException("Booking not found: $bookingId") }

        if (booking.status == BookingStatus.CANCELLED) {
            throw IllegalStateException("Booking is already cancelled")
        }

        val slot = slotRepository.findByIdForUpdate(booking.slotId)
            ?: throw IllegalArgumentException("Slot not found for booking: ${booking.slotId}")

        // Booking stornieren
        booking.status = BookingStatus.CANCELLED
        bookingRepository.save(booking)

        // Slot wieder freigeben
        slot.status = SlotStatus.FREE
        slot.bookingId = null
        slotRepository.save(slot)

        return booking
    }
}
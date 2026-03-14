package com.example.booking

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import java.time.OffsetDateTime

@RestController
@RequestMapping("/debug")
class DebugController(
    private val slotRepository: SlotRepository,
    private val bookingRepository: BookingRepository,
    private val bookingService: BookingService
) {

    @PostMapping("/slots")
    @ResponseStatus(HttpStatus.CREATED)
    fun createSlot(@RequestBody req: CreateSlotRequest): Slot {
        val slot = Slot(
            providerId = req.providerId,
            serviceId = req.serviceId,
            startAt = req.startAt,
            endAt = req.endAt,
            status = SlotStatus.FREE
        )
        return slotRepository.save(slot)
    }

    @GetMapping("/slots/{id}")
    fun getSlot(@PathVariable id: Long): Slot =
        slotRepository.findById(id).orElseThrow { NotFoundException("Slot not found: $id") }

    @GetMapping("/providers/{providerId}/slots/free")
    fun listFreeSlots(
        @PathVariable providerId: Long,
        @RequestParam from: OffsetDateTime,
        @RequestParam to: OffsetDateTime
    ): List<Slot> =
        slotRepository.findAllByProviderIdAndStartAtBetweenAndStatus(
            providerId = providerId,
            from = from,
            to = to,
            status = SlotStatus.FREE
        )

    @PostMapping("/bookings")
    fun book(@RequestBody req: BookSlotRequest): Booking =
        bookingService.bookSlot(customerId = req.customerId, slotId = req.slotId)

    @PostMapping("/bookings/{bookingId}/cancel")
    fun cancelBooking(@PathVariable bookingId: Long): Booking =
        bookingService.cancelBooking(bookingId)

    @GetMapping("/customers/{customerId}/bookings")
    fun getBookingsForCustomer(@PathVariable customerId: Long): List<Booking> =
        bookingRepository.findAllByCustomerId(customerId)
}
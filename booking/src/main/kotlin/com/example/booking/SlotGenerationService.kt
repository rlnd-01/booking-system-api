package com.example.booking

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneOffset

@Service
class SlotGenerationService(
    private val availabilityRepository: AvailabilityRepository,
    private val serviceOfferingRepository: ServiceOfferingRepository,
    private val slotRepository: SlotRepository
) {

    @Transactional
    fun generateSlots(providerId: Long, date: LocalDate): List<Slot> {
        val dayOfWeek = date.dayOfWeek
        val availabilities = availabilityRepository.findAllByProviderIdAndDayOfWeek(providerId, dayOfWeek)
        val services = serviceOfferingRepository.findAllByProviderId(providerId)

        val generatedSlots = mutableListOf<Slot>()

        for (availability in availabilities) {
            for (service in services) {
                var currentStart = date.atTime(availability.startTime).atOffset(ZoneOffset.UTC)
                val availabilityEnd = date.atTime(availability.endTime).atOffset(ZoneOffset.UTC)

                while (currentStart.plusMinutes(service.durationMinutes.toLong()) <= availabilityEnd) {
                    val currentEnd = currentStart.plusMinutes(service.durationMinutes.toLong())

                    val slot = Slot(
                        providerId = providerId,
                        serviceId = service.id!!,
                        startAt = currentStart,
                        endAt = currentEnd,
                        status = SlotStatus.FREE
                    )

                    try {
                        val saved = slotRepository.save(slot)
                        generatedSlots.add(saved)
                    } catch (_: Exception) {
                        // Slot existiert schon wegen UNIQUE(provider_id, start_at, end_at)
                        // -> einfach ignorieren
                    }

                    currentStart = currentEnd
                }
            }
        }

        return generatedSlots
    }
}

package com.example.booking

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/debug")
class ProviderDebugController(
    private val providerProfileRepository: ProviderProfileRepository,
    private val serviceOfferingRepository: ServiceOfferingRepository,
    private val availabilityRepository: AvailabilityRepository,
    private val slotGenerationService: SlotGenerationService
) {

    @PostMapping("/provider-profile")
    @ResponseStatus(HttpStatus.CREATED)
    fun createProviderProfile(@RequestBody req: CreateProviderProfileRequest): ProviderProfile {
        val profile = ProviderProfile(
            userId = req.userId,
            displayName = req.displayName
        )
        return providerProfileRepository.save(profile)
    }

    @PostMapping("/service-offering")
    @ResponseStatus(HttpStatus.CREATED)
    fun createServiceOffering(@RequestBody req: CreateServiceOfferingRequest): ServiceOffering {
        val service = ServiceOffering(
            providerId = req.providerId,
            name = req.name,
            durationMinutes = req.durationMinutes,
            priceCents = req.priceCents
        )
        return serviceOfferingRepository.save(service)
    }

    @PostMapping("/availability")
    @ResponseStatus(HttpStatus.CREATED)
    fun createAvailability(@RequestBody req: CreateAvailabilityRequest): Availability {
        val availability = Availability(
            providerId = req.providerId,
            dayOfWeek = req.dayOfWeek,
            startTime = req.startTime,
            endTime = req.endTime
        )
        return availabilityRepository.save(availability)
    }

    @PostMapping("/generate-slots")
    fun generateSlots(@RequestBody req: GenerateSlotsRequest): List<Slot> {
        return slotGenerationService.generateSlots(
            providerId = req.providerId,
            date = req.date
        )
    }
}

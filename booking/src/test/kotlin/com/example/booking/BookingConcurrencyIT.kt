package com.example.booking

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import java.time.OffsetDateTime
import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

@Testcontainers
@SpringBootTest
class BookingConcurrencyIT @Autowired constructor(
    private val slotRepository: SlotRepository,
    private val bookingRepository: BookingRepository,
    private val bookingService: BookingService
) {

    companion object {
        @Container
        @JvmStatic
        val postgres = PostgreSQLContainer<Nothing>("postgres:16").apply {
            withDatabaseName("testdb")
            withUsername("test")
            withPassword("test")
        }

        @JvmStatic
        @DynamicPropertySource
        fun datasourceProps(registry: DynamicPropertyRegistry) {
            registry.add("spring.datasource.url") { postgres.jdbcUrl }
            registry.add("spring.datasource.username") { postgres.username }
            registry.add("spring.datasource.password") { postgres.password }
            registry.add("spring.jpa.hibernate.ddl-auto") { "update" }
            registry.add("spring.jpa.open-in-view") { "false" }
        }
    }

    @Test
    fun tenParallelBookingsExactlyOneSuccess() {
        bookingRepository.deleteAll()
        slotRepository.deleteAll()

        val slot = slotRepository.save(
            Slot(
                providerId = 1,
                serviceId = 1,
                startAt = OffsetDateTime.parse("2026-02-27T10:00:00+01:00"),
                endAt = OffsetDateTime.parse("2026-02-27T10:30:00+01:00"),
                status = SlotStatus.FREE
            )
        )

        val threads = 10
        val pool = Executors.newFixedThreadPool(threads)

        val ready = CountDownLatch(threads)
        val startGun = CountDownLatch(1)

        val futures = (1..threads).map { i ->
            pool.submit<Boolean> {
                ready.countDown()
                startGun.await(5, TimeUnit.SECONDS)

                try {
                    bookingService.bookSlot(
                        customerId = 1000L + i,
                        slotId = slot.id!!
                    )
                    true
                } catch (ex: Exception) {
                    false
                }
            }
        }

        assertTrue(ready.await(5, TimeUnit.SECONDS))
        startGun.countDown()

        val results = futures.map { it.get() }

        pool.shutdown()
        pool.awaitTermination(5, TimeUnit.SECONDS)

        val successCount = results.count { it }
        val failCount = results.count { !it }

        assertEquals(1, successCount)
        assertEquals(threads - 1, failCount)

        val allBookings = bookingRepository.findAll()
        assertEquals(1, allBookings.size)
        assertEquals(slot.id!!, allBookings.first().slotId)

        val reloadedSlot = slotRepository.findById(slot.id!!).orElseThrow()
        assertEquals(SlotStatus.BOOKED, reloadedSlot.status)
        assertTrue(reloadedSlot.bookingId != null)
    }
}
package com.example.booking

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import jakarta.persistence.LockModeType
import java.time.OffsetDateTime

interface SlotRepository : JpaRepository<Slot, Long> {

    // Pessimistic Lock -> entspricht in Postgres einem SELECT ... FOR UPDATE
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Slot s where s.id = :id")
    fun findByIdForUpdate(@Param("id") id: Long): Slot?

    fun findAllByProviderIdAndStartAtBetweenAndStatus(
        providerId: Long,
        from: OffsetDateTime,
        to: OffsetDateTime,
        status: SlotStatus
    ): List<Slot>
}

package com.example.booking

import org.springframework.data.jpa.repository.JpaRepository

interface ProviderProfileRepository : JpaRepository<ProviderProfile, Long> {
    fun findByUserId(userId: Long): ProviderProfile?
}

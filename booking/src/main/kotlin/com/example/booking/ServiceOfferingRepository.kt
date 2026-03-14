package com.example.booking

import org.springframework.data.jpa.repository.JpaRepository

interface ServiceOfferingRepository : JpaRepository<ServiceOffering, Long> {
    fun findAllByProviderId(providerId: Long): List<ServiceOffering>
}

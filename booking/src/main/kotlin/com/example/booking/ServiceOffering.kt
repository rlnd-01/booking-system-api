package com.example.booking

import jakarta.persistence.*

@Entity
@Table(name = "service_offering")
class ServiceOffering(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(name = "provider_id", nullable = false)
    var providerId: Long,

    @Column(nullable = false)
    var name: String,

    @Column(name = "duration_minutes", nullable = false)
    var durationMinutes: Int,

    @Column(name = "price_cents", nullable = false)
    var priceCents: Int
)

package com.example.booking

import jakarta.persistence.*

@Entity
@Table(
    name = "provider_profile",
    uniqueConstraints = [
        UniqueConstraint(name = "uk_provider_profile_user_id", columnNames = ["user_id"])
    ]
)
class ProviderProfile(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(name = "user_id", nullable = false)
    var userId: Long,

    @Column(name = "display_name", nullable = false)
    var displayName: String
)

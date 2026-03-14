package com.example.booking

import jakarta.persistence.*

@Entity
@Table(
    name = "app_user",
    uniqueConstraints = [UniqueConstraint(name = "uk_user_email", columnNames = ["email"])]
)
class User(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(nullable = false)
    var email: String,

    @Column(nullable = false)
    var passwordHash: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var role: Role = Role.CUSTOMER
)

enum class Role { CUSTOMER, PROVIDER, ADMIN }
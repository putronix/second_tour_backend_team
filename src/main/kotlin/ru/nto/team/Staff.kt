package ru.nto.team

import jakarta.persistence.*

@Entity
@Table(name = "staff")
class Staff(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Long = 0,
    @Column(name = "code", unique = true, nullable = false)
    var code: String = "",
    @Column(name = "full_name", nullable = false)
    var fullName: String = "",
)
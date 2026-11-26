package ru.nto.team

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "pass_request")
class PassRequest(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Long = 0,
    @ManyToOne(optional = false)
    @JoinColumn(name = "host_id", nullable = false)
    var host: Staff,
    @Column(name = "full_name", nullable = false)
    var fullName: String,
    @Column(name = "phone", nullable = false)
    var phone: String,
    @Column(name = "organization")
    var organization: String?,
    @Column(name = "purpose", nullable = false)
    var purpose: String,
    @Column(name = "valid_from", nullable = false)
    var validFrom: LocalDateTime,
    @Column(name = "valid_to", nullable = false)
    var validTo: LocalDateTime,
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    var status: RequestStatus,
    @Column(name = "comment")
    var comment: String?,
    @Column(name = "created_at", nullable = false)
    var createdAt: LocalDateTime,
    @Column(name = "updated_at", nullable = false)
    var updatedAt: LocalDateTime,
)
package ru.nto.team

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class StaffService(private val staff: StaffRepository) {
    @Transactional(readOnly = true)
    fun authenticate(code: String): Staff {
        if (!RequestValidation.isValidCode(code)) throw ApiException(400, "Invalid code format")
        return staff.findByCode(code) ?: throw ApiException(401, "Unauthorized")
    }

    fun profile(code: String): ProfileDto = ProfileDto(authenticate(code).fullName)
}
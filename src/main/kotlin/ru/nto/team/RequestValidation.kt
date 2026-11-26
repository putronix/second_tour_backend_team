package ru.nto.team

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

class ValidatedCreate(
    val fullName: String,
    val phone: String,
    val organization: String?,
    val purpose: String,
    val validFrom: LocalDateTime,
    val validTo: LocalDateTime,
)

class ValidatedDecision(val status: RequestStatus, val comment: String?)

object RequestValidation {
    private val CODE = Regex("^[A-Za-z0-9]{4}$")
    private val PHONE = Regex("^\\+7[0-9]{10}$")
    private val DATE_SHAPE = Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}$")
    private val FORMAT = DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss").withResolverStyle(ResolverStyle.STRICT)

    fun isValidCode(code: String) = CODE.matches(code)

    fun parseDate(value: String): LocalDateTime? {
        if (!DATE_SHAPE.matches(value)) return null
        return try {
            LocalDateTime.parse(value, FORMAT)
        } catch (e: Exception) {
            null
        }
    }

    fun validateCreate(body: CreateRequestBody, now: LocalDateTime): ValidatedCreate {
        val errors = linkedMapOf<String, String>()

        val fullName = body.fullName?.trim()
        if (fullName.isNullOrEmpty()) errors["fullName"] = "Поле обязательно"
        else if (fullName.length !in 5..150) errors["fullName"] = "Длина должна быть от 5 до 150 символов"

        val phone = body.phone?.trim()
        if (phone.isNullOrEmpty()) errors["phone"] = "Поле обязательно"
        else if (!PHONE.matches(phone)) errors["phone"] = "Формат: +7 и 10 цифр"

        val organization = body.organization?.trim()?.ifEmpty { null }
        if (organization != null && organization.length > 150) errors["organization"] = "Не более 150 символов"

        val purpose = body.purpose?.trim()
        if (purpose.isNullOrEmpty()) errors["purpose"] = "Поле обязательно"
        else if (purpose.length !in 5..200) errors["purpose"] = "Длина должна быть от 5 до 200 символов"

        val fromRaw = body.validFrom?.trim()
        var from: LocalDateTime? = null
        if (fromRaw.isNullOrEmpty()) errors["validFrom"] = "Поле обязательно"
        else {
            from = parseDate(fromRaw)
            if (from == null) errors["validFrom"] = "Неверный формат даты yyyy-MM-dd'T'HH:mm:ss"
            else if (from.isBefore(now)) errors["validFrom"] = "Начало не может быть в прошлом"
        }

        val toRaw = body.validTo?.trim()
        var to: LocalDateTime? = null
        if (toRaw.isNullOrEmpty()) errors["validTo"] = "Поле обязательно"
        else {
            to = parseDate(toRaw)
            if (to == null) errors["validTo"] = "Неверный формат даты yyyy-MM-dd'T'HH:mm:ss"
            else if (from != null) {
                if (!to.isAfter(from)) errors["validTo"] = "Окончание должно быть позже начала"
                else if (to.toLocalDate() != from.toLocalDate()) errors["validTo"] = "Окончание должно быть в тот же день"
            }
        }

        if (errors.isNotEmpty()) throw ValidationException(errors)
        return ValidatedCreate(fullName!!, phone!!, organization, purpose!!, from!!, to!!)
    }

    fun validateDecision(body: DecisionBody): ValidatedDecision {
        val errors = linkedMapOf<String, String>()
        val status = when (body.status?.trim()) {
            "APPROVED" -> RequestStatus.APPROVED
            "REJECTED" -> RequestStatus.REJECTED
            else -> null
        }
        if (status == null) errors["status"] = "Допустимы только APPROVED и REJECTED"
        var comment: String? = null
        if (status == RequestStatus.REJECTED) {
            comment = body.comment?.trim()
            if (comment.isNullOrEmpty()) errors["comment"] = "Комментарий обязателен"
            else if (comment.length > 500) errors["comment"] = "Не более 500 символов"
        }
        if (errors.isNotEmpty()) throw ValidationException(errors)
        return ValidatedDecision(status!!, comment)
    }
}
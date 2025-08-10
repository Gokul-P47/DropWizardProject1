package com.gokul.service

import com.gokul.model.AttendanceList
import java.time.DateTimeException
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class AttendanceManager {
    companion object {
        val attendanceList = AttendanceList()
    }

    fun checkIn(empId: String, checkInDateTime: String): String {
        val parsedDateTime = validateDateTime(checkInDateTime)

        if (parsedDateTime == null) {
            return "Invalid dateTime. Check-in failed."
        }

        return if (attendanceList.add(empId, parsedDateTime)) {
            val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")
            "Check-in successful!\nEmployee Id: $empId DateTime: ${parsedDateTime.format(formatter)}"
        } else {
            "Employee has already checked in today. Check-in failed."
        }
    }

    private fun validateDateTime(inputDateTime: String): LocalDateTime? {
        val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")

        return if (inputDateTime.isBlank()) {
            LocalDateTime.now()
        } else {
            try {
                val dateTime = LocalDateTime.parse(inputDateTime, formatter)
                if (dateTime.isAfter(LocalDateTime.now())) null else dateTime
            } catch (e: DateTimeException) {
                null
            }
        }
    }
}

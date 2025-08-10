package com.gokul.model

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

class AttendanceList : ArrayList<Attendance>() {


    fun add(empId: String, dateTime: LocalDateTime): Boolean {
        if (hasAlreadyCheckedIn(empId, dateTime)) {
            return false
        }
        return super.add(Attendance(empId, dateTime))
    }

    fun hasAlreadyCheckedIn(empId: String, inputDateTime: LocalDateTime): Boolean {
        return this.any {
            it.empId == empId && it.checkInDateTime.toLocalDate() == inputDateTime.toLocalDate()
        }
    }

    fun validateCheckOut(empId: String, checkOutDateTime: LocalDateTime): Attendance? {
        return this.find {
            it.empId == empId &&
                    it.checkInDateTime.toLocalDate() == checkOutDateTime.toLocalDate() &&
                    it.checkOutDateTime == null &&
                    it.checkInDateTime.truncatedTo(ChronoUnit.MINUTES) < checkOutDateTime.truncatedTo(ChronoUnit.MINUTES)
        }
    }

    fun delete(empId: String, date: LocalDate): Boolean {
        return this.removeIf { it.empId == empId && it.checkInDateTime.toLocalDate() == date }
    }
}

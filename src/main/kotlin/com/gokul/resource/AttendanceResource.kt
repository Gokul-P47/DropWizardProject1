package com.gokul.resource

import com.gokul.model.AttendanceList
import java.time.DateTimeException
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.ws.rs.*
import javax.ws.rs.core.MediaType
import javax.ws.rs.core.Response
import io.dropwizard.jersey.PATCH

@Path("/attendance")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class AttendanceResource {

    companion object {
        val attendanceList = AttendanceList()
    }

    data class CheckInRequest(
        val empId: String="",
        val checkInDateTime: String=""
    )

    @POST
    @Path("/checkin")
    fun checkIn(request: CheckInRequest): Response {
        val parsedDateTime = parseDateTime(request.checkInDateTime)
            ?: return Response.status(Response.Status.BAD_REQUEST).entity(mapOf("error" to "Invalid date time format")).build()

        val added = attendanceList.add(request.empId, parsedDateTime)

        return if (added) {
            val formatted = parsedDateTime.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"))
            Response.ok(mapOf("message" to "Check-in successful", "empId" to request.empId, "checkIn" to formatted)).build()
        } else {
            Response.status(Response.Status.BAD_REQUEST).entity(mapOf("error" to "Employee has already checked in today")).build()
        }
    }

    data class CheckOutRequest(
        val empId: String = "",
        val checkOutDateTime: String = ""
    )

    @PATCH
    @Path("/checkout")
    fun checkOut(
        @QueryParam("empId") empId: String,
        request: CheckOutRequest
    ): Response {
        val parsedDateTime = parseDateTime(request.checkOutDateTime)
            ?: return Response.status(Response.Status.BAD_REQUEST)
                .entity(mapOf("error" to "Invalid date format"))
                .build()

        val attendance = attendanceList.validateCheckOut(empId, parsedDateTime)
            ?: return Response.status(Response.Status.BAD_REQUEST)
                .entity(mapOf("error" to "No valid check-in found for checkout"))
                .build()

        attendance.checkOut(parsedDateTime)

        val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")
        return Response.ok(
            mapOf(
                "message" to "Check-out successful",
                "empId" to empId,
                "checkIn" to attendance.checkInDateTime.format(formatter),
                "checkOut" to attendance.checkOutDateTime?.format(formatter),
                "hoursWorked" to "${attendance.workingHrs.toHours()} hours"
            )
        ).build()
    }

    @GET
    fun getAllAttendance(): Response {
        val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")
        val result = attendanceList.map {
            mapOf(
                "empId" to it.empId,
                "checkIn" to it.checkInDateTime.format(formatter),
                "checkOut" to it.checkOutDateTime?.format(formatter),
                "hoursWorked" to "${it.workingHrs.toHours()} hours"
            )
        }
        return Response.ok(result).build()
    }

    private fun parseDateTime(input: String): LocalDateTime? {
        return try {
            val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")
            val dateTime = LocalDateTime.parse(input, formatter)
            if (dateTime.isAfter(LocalDateTime.now())) null else dateTime
        } catch (e: DateTimeException) {
            null
        }
    }
}
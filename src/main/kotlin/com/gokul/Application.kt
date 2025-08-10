package com.gokul
import com.gokul.resource.AttendanceResource
import io.dropwizard.Application
import io.dropwizard.setup.Environment
class Application : Application<AttendanceConfiguration>() {
    override fun run(configuration: AttendanceConfiguration, environment: Environment) {
        val resource = AttendanceResource()
        environment.jersey().register(resource)
    }
}
fun main(args: Array<String>) {
    Application().run(*args)
}
package com.rahulabrol.dsa.visualiser

import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

/** The optional server. The app never depends on it (see docs/ARCHITECTURE.md). */
const val SERVER_PORT = 8080

const val HEALTH_TEXT = "DSA Visualiser server: ok"

fun main() {
    embeddedServer(Netty, port = SERVER_PORT, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    routing {
        get("/") {
            call.respondText(HEALTH_TEXT)
        }
    }
}
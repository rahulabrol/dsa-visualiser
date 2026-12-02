package com.rahulabrol.dsa.visualiser

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
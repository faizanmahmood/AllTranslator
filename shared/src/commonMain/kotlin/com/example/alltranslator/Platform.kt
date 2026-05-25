package com.example.alltranslator

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
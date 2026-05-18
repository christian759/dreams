package com.ceo3.dreams

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
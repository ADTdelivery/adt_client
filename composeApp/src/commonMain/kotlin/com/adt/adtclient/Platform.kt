package com.adt.adtclient

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
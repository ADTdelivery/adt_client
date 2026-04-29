package com.adt.adtclient.util

import java.time.LocalDate

actual fun todayDate(): String = LocalDate.now().toString()

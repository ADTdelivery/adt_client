package com.adt.adtclient.sell.domain.model

data class Vehicle(
    val id: Int,
    val model: String,
    val fullName: String,
    val code: String,
    val motor: String,
    val price: Double,
    val downPayment: Double, // Inicial
    val weeklyPayment: Double = 287.0,
    val paymentWeeks: Int = 108, // 25 meses
    val mileage: Int = 0,
    val condition: String = "New",
    val stockStatus: VehicleStockStatus = VehicleStockStatus.IN_STOCK,
    val imageRes: String = "",
    val features: List<String> = listOf(
        "Soat por un año",
        "GPS 24/7",
        "Tarjeta y Placa / Garantía",
        "Llanta de repuesto y kit de herramientas"
    )
)

enum class VehicleStockStatus {
    IN_STOCK,
    LIMITED_STOCK,
    OUT_OF_STOCK
}

object VehicleInventory {
    val vehicles = listOf(
        Vehicle(
            id = 1,
            model = "Deluxe",
            fullName = "Moto deluxe motor 200",
            code = "moto_deluxe_200",
            motor = "Motor 200",
            price = 9749.0,
            downPayment = 2000.0,
            stockStatus = VehicleStockStatus.IN_STOCK
        ),
        Vehicle(
            id = 2,
            model = "Duramax",
            fullName = "Moto duramax motor 225",
            code = "moto_duramax_225",
            motor = "Motor 225",
            price = 10749.0,
            downPayment = 3000.0,
            stockStatus = VehicleStockStatus.IN_STOCK
        )
    )
}

package edu.istu.achipiga.lb5.domain.model

data class Flight(
    val departureAirportId: Int,
    val arrivalAirportId: Int,
    val departureIata: String,
    val departureName: String,
    val arrivalIata: String,
    val arrivalName: String,
    val flightNumber: String,
    val isFavorite: Boolean,
)

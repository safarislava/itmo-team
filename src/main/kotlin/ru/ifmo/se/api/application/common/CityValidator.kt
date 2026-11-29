package ru.ifmo.se.api.application.common

interface CityValidator {
    fun isValid(cityName: String): Boolean
}

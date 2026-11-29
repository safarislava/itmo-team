package ru.ifmo.se.api.application.auth

import ru.ifmo.se.api.domain.person.Person

interface AccessTokenGenerator {
    fun generate(person: Person): String
}

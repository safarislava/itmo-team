package ru.ifmo.se.api.application.common

import org.springframework.transaction.support.TransactionTemplate

fun <T : Any> TransactionTemplate.inTransaction(block: () -> T): T = checkNotNull(execute { block() })

package com.example.paradigmasdesoftware.excepciones

class FuelPriceNotAvailableException(
    message: String = "The fuel price API is not available",
    cause: Throwable? = null
) : Exception(message, cause)

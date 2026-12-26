package com.example.paradigmasdesoftware.excepciones

class InvalidRouteDataException(
    message: String = "The route data provided is not valid",
    cause: Throwable? = null
) : Exception(message, cause)

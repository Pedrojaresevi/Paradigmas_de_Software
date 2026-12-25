package com.example.paradigmasdesoftware.excepciones

class PlaceNotFoundException(
    message: String = "El lugar de interés indicado no está dado de alta",
    cause: Throwable? = null
) : Exception(message, cause)

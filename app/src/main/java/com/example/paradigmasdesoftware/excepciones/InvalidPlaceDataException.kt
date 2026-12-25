package com.example.paradigmasdesoftware.excepciones

class InvalidPlaceDataException(
    message: String = "Los datos del lugar de interés no son válidos (el nombre es obligatorio)",
    cause: Throwable? = null
) : Exception(message, cause)

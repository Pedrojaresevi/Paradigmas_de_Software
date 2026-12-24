package com.example.paradigmasdesoftware.excepciones

class InvalidCoordinatesException(
    message: String = "Las coordenadas no tienen un formato válido o están fuera de los límites",
    cause: Throwable? = null
) : Exception(message, cause)

package com.example.paradigmasdesoftware.excepciones

class MapServiceUnavailableException(
    message: String = "El servicio de mapas no está disponible en este momento",
    cause: Throwable? = null
) : Exception(message, cause)

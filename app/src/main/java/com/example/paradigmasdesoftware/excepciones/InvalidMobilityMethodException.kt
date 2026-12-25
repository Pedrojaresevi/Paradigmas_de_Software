package com.example.paradigmasdesoftware.excepciones

class InvalidMobilityMethodException(
    message: String = "El método de movilidad indicado no es válido",
    cause: Throwable? = null
) : Exception(message, cause)

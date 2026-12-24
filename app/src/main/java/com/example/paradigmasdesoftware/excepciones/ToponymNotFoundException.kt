package com.example.paradigmasdesoftware.excepciones

class ToponymNotFoundException(
    message: String = "El topónimo no corresponde a ninguna ubicación real",
    cause: Throwable? = null
) : Exception(message, cause)

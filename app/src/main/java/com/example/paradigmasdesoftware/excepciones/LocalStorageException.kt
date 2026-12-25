package com.example.paradigmasdesoftware.excepciones

class LocalStorageException(
    message: String = "El almacenamiento local del dispositivo no está disponible",
    cause: Throwable? = null
) : Exception(message, cause)

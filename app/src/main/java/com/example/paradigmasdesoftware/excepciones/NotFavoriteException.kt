package com.example.paradigmasdesoftware.excepciones

class NotFavoriteException(
    message: String = "El elemento no está marcado como favorito",
    cause: Throwable? = null
) : Exception(message, cause)

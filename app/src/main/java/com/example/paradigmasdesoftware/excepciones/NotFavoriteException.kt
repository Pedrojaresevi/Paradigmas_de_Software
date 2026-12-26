package com.example.paradigmasdesoftware.excepciones

class NotFavoriteException(
    message: String = "The element is not marked as favorite",
    cause: Throwable? = null
) : Exception(message, cause)

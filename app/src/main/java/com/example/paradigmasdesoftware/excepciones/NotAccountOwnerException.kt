package com.example.paradigmasdesoftware.excepciones

class NotAccountOwnerException(
    message: String = "The account does not belong to the signed-in user",
    cause: Throwable? = null
) : Exception(message, cause)

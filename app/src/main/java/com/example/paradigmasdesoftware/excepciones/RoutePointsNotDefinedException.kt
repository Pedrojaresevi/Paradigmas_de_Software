package com.example.paradigmasdesoftware.excepciones

class RoutePointsNotDefinedException(
    message: String = "Se requieren tanto el origen como el destino definidos para invertir la ruta",
    cause: Throwable? = null
) : Exception(message, cause)

package com.example.paradigmasdesoftware.excepciones

class VehicleNotFoundException(
    message: String = "El vehículo indicado no existe o no está registrado",
    cause: Throwable? = null
) : Exception(message, cause)

package com.example.paradigmasdesoftware.modelo

/**
 * Coste estimado de combustible de una ruta en coche (HU19): litros
 * consumidos según el consumo medio del vehículo y precio actual del
 * combustible devuelto por la API de precios.
 */
data class CosteCombustible(
    val costeEuros: Double,
    val litrosConsumidos: Double,
    val precioPorLitro: Double
)

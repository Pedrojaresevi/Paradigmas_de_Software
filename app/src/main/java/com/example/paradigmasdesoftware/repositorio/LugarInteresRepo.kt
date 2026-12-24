package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.LugarInteres

/**
 * Contrato que define qué operaciones ofrece el repositorio de lugares de
 * interés. Permite intercambiar la implementación real (Firebase) por un doble
 * en memoria en las pruebas de aceptación (patrón Repository).
 *
 * Solo operaciones de persistencia: la validación de las coordenadas y el
 * control de sesión son responsabilidad del servicio (SUT).
 */
interface LugarInteresRepo {
    suspend fun darAltaLugar(lugar: LugarInteres): Boolean
}

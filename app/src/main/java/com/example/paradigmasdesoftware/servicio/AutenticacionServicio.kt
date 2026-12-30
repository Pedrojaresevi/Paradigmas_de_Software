package com.example.paradigmasdesoftware.servicio

import com.example.paradigmasdesoftware.modelo.Usuario
import com.example.paradigmasdesoftware.repositorio.AutenticacionRepo

/**
 * SUT (System Under Test) de la HU01: registro de usuarios.
 * Contiene la lógica de negocio (validaciones); el repositorio solo persiste
 * y expone el estado real de la conexión.
 *
 * ATDD: implementación mínima SIN lógica para que las pruebas de aceptación fallen.
 */
class AutenticacionServicio(
    private val autenticacionRepo: AutenticacionRepo
) {
    suspend fun registrar(email: String, contraseña: String): Usuario {
        // TODO ATDD: implementar en mini-iteraciones durante la iteración 1
        //   HU01-E04 → NoConnectionException
        //   HU01-E03 → InvalidEmailException / UserAlreadyExistsException
        //   HU01-E02 → WeakPasswordException
        //   HU01-E01 → guardar y devolver el Usuario con autenticacionRepo.registrar(...)
        throw NotImplementedError("SUT sin implementar todavía")
    }
}
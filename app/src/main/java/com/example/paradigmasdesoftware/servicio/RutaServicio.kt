package com.example.paradigmasdesoftware.servicio

import com.example.paradigmasdesoftware.repositorio.RutaRepo

/**
 * SUT (System Under Test) de la gestión de rutas.
 * Contiene la lógica de negocio (validaciones); el repositorio solo persiste.
 *
 * ATDD: implementación mínima SIN lógica para que las pruebas de aceptación fallen.
 *
 * Nota: la HU17 (selección del tipo de combustible del vehículo) vive ahora en
 * [VehiculoServicio], porque el combustible es un atributo del vehículo. Los
 * métodos de rutas se añadirán con las historias que los requieran.
 */
class RutaServicio(
    private val rutaRepo: RutaRepo
)

package com.example.paradigmasdesoftware.config

/**
 * Credenciales de las APIs externas usadas por la aplicación.
 *
 * Se almacenan en el repositorio igual que google-services.json para que la
 * compilación de Azure Pipelines funcione sin configuración adicional.
 * Son claves de los planes gratuitos: su uso está limitado por cuota diaria
 * (Openrouteservice) o por cargas de mapa al mes (Mapbox).
 */
object ClavesApi {
    /** Openrouteservice: cálculo de rutas y geocoding (https://openrouteservice.org). */
    const val CLAVE_OPENROUTESERVICE =
        "eyJvcmciOiI1YjNjZTM1OTc4NTExMTAwMDFjZjYyNDgiLCJpZCI6ImY4ZmZmOThiZGQ4ZDQ5NmQ5NWExYTA4NzM0YjA3YzFiIiwiaCI6Im11cm11cjY0In0="

    /** Mapbox: librería de mapas, token público de cliente (https://www.mapbox.com). */
    const val TOKEN_MAPBOX =
        "pk.eyJ1IjoicGVkcm9qYXJlc2V2aSIsImEiOiJjbXkzb2M0aW4wb3Y3MnhvMXhjaHFibTRpIn0.NEgBTbpdcXEqxnsBd6h8MQ"
}

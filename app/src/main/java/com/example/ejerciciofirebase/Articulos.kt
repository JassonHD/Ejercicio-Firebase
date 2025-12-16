package com.example.ejerciciofirebase
data class Articulos(
    // Es crucial que sean 'var' y tengan valores por defecto (null)
    // para que Firebase pueda mapear los datos correctamente.
    var codigo: String? = null,
    var descripcion: String? = null,
    var precio: Double? = null
)
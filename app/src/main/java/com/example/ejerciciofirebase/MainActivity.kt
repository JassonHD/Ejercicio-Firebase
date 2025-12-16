package com.example.ejerciciofirebase

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity() {

    // 1. Declaración de las variables de Firebase y Vistas
    private lateinit var database: FirebaseDatabase
    private lateinit var et_codigo: EditText
    private lateinit var et_descripcion: EditText
    private lateinit var et_precio: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 2. Inicializar Firebase
        database = FirebaseDatabase.getInstance()

        // 3. Inicializar Vistas (EditTexts)
        et_codigo = findViewById(R.id.et_codigo)
        et_descripcion = findViewById(R.id.et_descripcion)
        et_precio = findViewById(R.id.et_precio)

        // 4. Configurar Listeners para Botones
        findViewById<Button>(R.id.btn_insertar).setOnClickListener { insertarArticulo() }
        findViewById<Button>(R.id.btn_consultar).setOnClickListener { consultarArticulo() }
        findViewById<Button>(R.id.btn_eliminar).setOnClickListener { eliminarArticulo() }
        findViewById<Button>(R.id.btn_modificar).setOnClickListener { modificarArticulo() }
        findViewById<Button>(R.id.btn_limpiar).setOnClickListener { limpiarCampos() }
    }

    // --- FUNCIÓN A: INSERTAR ARTÍCULOS NUEVOS ---
    private fun insertarArticulo() {
        val codigo = et_codigo.text.toString().trim()
        val descripcion = et_descripcion.text.toString().trim()
        val precioText = et_precio.text.toString().trim()

        if (codigo.isEmpty() || descripcion.isEmpty() || precioText.isEmpty()) {
            Toast.makeText(this, "Debe completar todos los campos.", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val precio = precioText.toDouble()
            val articulo = Articulos(codigo, descripcion, precio)

            // Usamos el código como clave única para el nodo
            database.getReference("articulos").child(codigo).setValue(articulo)
                .addOnSuccessListener {
                    Toast.makeText(this, "Artículo '$codigo' insertado.", Toast.LENGTH_SHORT).show()
                    limpiarCampos()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Error al insertar.", Toast.LENGTH_SHORT).show()
                }

        } catch (e: NumberFormatException) {
            Toast.makeText(this, "El precio debe ser un número válido.", Toast.LENGTH_SHORT).show()
        }
    }

    // --- FUNCIÓN B: CONSULTAR ARTÍCULOS POR CÓDIGO ---
    private fun consultarArticulo() {
        val codigo = et_codigo.text.toString().trim()
        if (codigo.isEmpty()) {
            Toast.makeText(this, "Ingrese el código a consultar.", Toast.LENGTH_SHORT).show()
            return
        }

        val referenciaArticulo = database.getReference("articulos").child(codigo)

        referenciaArticulo.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val articulo = snapshot.getValue(Articulos::class.java)
                    if (articulo != null) {
                        et_descripcion.setText(articulo.descripcion)
                        // Aseguramos que el precio no sea nulo al mostrarlo
                        et_precio.setText(articulo.precio?.toString() ?: "")
                        Toast.makeText(this@MainActivity, "Artículo encontrado.", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@MainActivity, "Artículo no encontrado.", Toast.LENGTH_SHORT).show()
                    et_descripcion.setText("")
                    et_precio.setText("")
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Error de consulta: ${error.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    // --- FUNCIÓN C: ELIMINAR ARTÍCULOS POR CÓDIGO ---
    private fun eliminarArticulo() {
        val codigo = et_codigo.text.toString().trim()
        if (codigo.isEmpty()) {
            Toast.makeText(this, "Ingrese el código del artículo a eliminar.", Toast.LENGTH_SHORT).show()
            return
        }

        database.getReference("articulos").child(codigo).removeValue()
            .addOnSuccessListener {
                Toast.makeText(this, "Artículo '$codigo' eliminado.", Toast.LENGTH_SHORT).show()
                limpiarCampos()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error al eliminar.", Toast.LENGTH_SHORT).show()
            }
    }

    // --- FUNCIÓN D: MODIFICAR DESCRIPCIÓN Y PRECIO ---
    private fun modificarArticulo() {
        val codigo = et_codigo.text.toString().trim()
        val nuevaDescripcion = et_descripcion.text.toString().trim()
        val nuevoPrecioText = et_precio.text.toString().trim()

        if (codigo.isEmpty() || nuevaDescripcion.isEmpty() || nuevoPrecioText.isEmpty()) {
            Toast.makeText(this, "Complete todos los campos para modificar.", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val nuevoPrecio = nuevoPrecioText.toDouble()
            // Crear un objeto Articulos con los datos actualizados
            val articuloActualizado = Articulos(codigo, nuevaDescripcion, nuevoPrecio)

            // Reemplazar el nodo completo con setValue
            database.getReference("articulos").child(codigo).setValue(articuloActualizado)
                .addOnSuccessListener {
                    Toast.makeText(this, "Artículo '$codigo' modificado.", Toast.LENGTH_SHORT).show()
                    limpiarCampos()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Error al modificar.", Toast.LENGTH_SHORT).show()
                }

        } catch (e: NumberFormatException) {
            Toast.makeText(this, "El precio debe ser un número válido.", Toast.LENGTH_SHORT).show()
        }
    }

    // --- FUNCIÓN E: LIMPIAR CAMPOS ---
    private fun limpiarCampos() {
        et_codigo.setText("")
        et_descripcion.setText("")
        et_precio.setText("")
        et_codigo.requestFocus()
    }
}
package com.example.apagayprende

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.apagayprende.db.AppDao
import com.example.apagayprende.db.AppDatabase
import com.example.apagayprende.db.Cliente
import com.example.apagayprende.db.Pedido
import com.example.apagayprende.db.PedidoDetalle
import com.example.apagayprende.db.Producto
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var appDao: AppDao

    // Vistas para Clientes
    private lateinit var etClienteId: TextInputEditText
    private lateinit var etNombre: TextInputEditText
    private lateinit var etEmail: TextInputEditText

    // Vistas para Productos
    private lateinit var etNombreProducto: TextInputEditText
    private lateinit var etPrecioProducto: TextInputEditText

    // Vistas para Pedidos
    private lateinit var etIdClientePedido: TextInputEditText
    private lateinit var etIdProductoPedido: TextInputEditText
    private lateinit var etCantidadPedido: TextInputEditText

    // Vistas para Resultados
    private lateinit var tvResultados: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        appDao = AppDatabase.getInstance(this).appDao()
        vincularVistas()
        setupButtonClickListeners()
        refrescarListas()
    }

    private fun vincularVistas() {
        // Clientes
        etClienteId = findViewById(R.id.etClienteId)
        etNombre = findViewById(R.id.etNombre)
        etEmail = findViewById(R.id.etEmail)
        // Productos
        etNombreProducto = findViewById(R.id.etNombreProducto)
        etPrecioProducto = findViewById(R.id.etPrecioProducto)
        // Pedidos
        etIdClientePedido = findViewById(R.id.etIdClientePedido)
        etIdProductoPedido = findViewById(R.id.etIdProductoPedido)
        etCantidadPedido = findViewById(R.id.etCantidadPedido)
        // Resultados
        tvResultados = findViewById(R.id.tvResultados)
    }

    private fun setupButtonClickListeners() {
        // --- SECCIÓN CLIENTES ---
        setupClienteListeners()
        // --- SECCIÓN PRODUCTOS ---
        setupProductoListeners()
        // --- SECCIÓN PEDIDOS ---
        setupPedidoListeners()

        // --- Botón para Refrescar ---
        findViewById<Button>(R.id.btnRefrescar).setOnClickListener {
            refrescarListas()
            toast("Listas actualizadas.")
        }
    }

    private fun setupClienteListeners() {
        // CREAR CLIENTE
        findViewById<Button>(R.id.btnInsertarCliente).setOnClickListener {
            val nombre = etNombre.text.toString()
            val email = etEmail.text.toString()
            if (nombre.isBlank() || email.isBlank()) {
                toast("El nombre y el email no pueden estar vacíos.")
                return@setOnClickListener
            }
            lifecycleScope.launch(Dispatchers.IO) {
                appDao.insertarCliente(Cliente(nombre = nombre, email = email))
                log("Cliente '$nombre' creado.")
                refrescarListas()
                withContext(Dispatchers.Main) { limpiarCamposCliente() }
            }
        }

        // BUSCAR CLIENTE
        findViewById<Button>(R.id.btnBuscarCliente).setOnClickListener {
            val id = etClienteId.text.toString().toIntOrNull()
            if (id == null) {
                toast("Introduce un ID numérico para buscar.")
                return@setOnClickListener
            }
            lifecycleScope.launch(Dispatchers.IO) {
                val cliente = appDao.obtenerClientePorId(id)
                withContext(Dispatchers.Main) {
                    if (cliente != null) {
                        etNombre.setText(cliente.nombre)
                        etEmail.setText(cliente.email)
                        toast("Cliente con ID $id encontrado.")
                    } else {
                        toast("No se encontró cliente con ID $id.")
                        limpiarCamposCliente(mantenerId = true)
                    }
                }
            }
        }

        // ACTUALIZAR CLIENTE
        findViewById<Button>(R.id.btnActualizarCliente).setOnClickListener {
            val id = etClienteId.text.toString().toIntOrNull()
            val nombre = etNombre.text.toString()
            val email = etEmail.text.toString()
            if (id == null || nombre.isBlank() || email.isBlank()) {
                toast("Necesitas un ID, nombre y email para actualizar.")
                return@setOnClickListener
            }
            lifecycleScope.launch(Dispatchers.IO) {
                appDao.actualizarCliente(Cliente(id = id, nombre = nombre, email = email))
                log("Cliente con ID $id actualizado.")
                refrescarListas()
                withContext(Dispatchers.Main) { limpiarCamposCliente() }
            }
        }

        // ELIMINAR CLIENTE
        findViewById<Button>(R.id.btnEliminarCliente).setOnClickListener {
            val id = etClienteId.text.toString().toIntOrNull()
            if (id == null) {
                toast("Introduce un ID para eliminar.")
                return@setOnClickListener
            }
            lifecycleScope.launch(Dispatchers.IO) {
                val clienteAEliminar = Cliente(id = id, nombre = "", email = "") // Room solo necesita el ID
                appDao.eliminarCliente(clienteAEliminar)
                log("Cliente con ID $id eliminado.")
                refrescarListas()
                withContext(Dispatchers.Main) { limpiarCamposCliente() }
            }
        }
    }

    private fun setupProductoListeners() {
        // CREAR PRODUCTO
        findViewById<Button>(R.id.btnInsertarProducto).setOnClickListener {
            val nombre = etNombreProducto.text.toString()
            val precio = etPrecioProducto.text.toString().toDoubleOrNull()
            if (nombre.isBlank() || precio == null) {
                toast("Nombre y precio del producto son requeridos.")
                return@setOnClickListener
            }
            lifecycleScope.launch(Dispatchers.IO) {
                appDao.insertarProducto(Producto(nombre = nombre, precio = precio))
                log("Producto '$nombre' creado.")
                refrescarListas()
                withContext(Dispatchers.Main) {
                    etNombreProducto.text?.clear()
                    etPrecioProducto.text?.clear()
                }
            }
        }
    }

    private fun setupPedidoListeners() {
        // CREAR PEDIDO
        findViewById<Button>(R.id.btnCrearPedido).setOnClickListener {
            val idCliente = etIdClientePedido.text.toString().toIntOrNull()
            val idProducto = etIdProductoPedido.text.toString().toIntOrNull()
            val cantidad = etCantidadPedido.text.toString().toIntOrNull()

            if (idCliente == null || idProducto == null || cantidad == null || cantidad <= 0) {
                toast("Todos los campos del pedido son requeridos y la cantidad debe ser positiva.")
                return@setOnClickListener
            }
            lifecycleScope.launch(Dispatchers.IO) {
                try {
                    val pedido = Pedido(cliente_id = idCliente)
                    val detalles = listOf(PedidoDetalle(pedido_id = 0, producto_id = idProducto, cantidad = cantidad))
                    appDao.insertarPedidoConDetalles(pedido, detalles)
                    log("Pedido creado para el cliente ID:$idCliente con producto ID:$idProducto")
                    refrescarListas()
                } catch (e: Exception) {
                    log("Error al crear pedido: ${e.message}")
                    toast("Error: Verifica que los IDs de Cliente y Producto existan.")
                }
            }
        }
    }

    private fun refrescarListas() {
        lifecycleScope.launch(Dispatchers.IO) {
            val clientes = appDao.obtenerTodosLosClientes()
            val productos = appDao.obtenerTodosLosProductos()
            val pedidos = appDao.obtenerTodosLosPedidos()

            val textoResultados = StringBuilder().apply {
                append("--- CLIENTES (${clientes.size}) ---\n")
                clientes.forEach { append("ID: ${it.id}, ${it.nombre}, ${it.email}\n") }
                append("\n--- PRODUCTOS (${productos.size}) ---\n")
                productos.forEach { append("ID: ${it.id}, ${it.nombre}, Precio: ${it.precio}\n") }
                append("\n--- PEDIDOS (${pedidos.size}) ---\n")
                pedidos.forEach { append("ID Pedido: ${it.id}, ID Cliente: ${it.cliente_id}\n") }
            }

            withContext(Dispatchers.Main) {
                tvResultados.text = textoResultados.toString()
            }
        }
    }

    // --- Funciones de Utilidad ---
    private fun limpiarCamposCliente(mantenerId: Boolean = false) {
        if (!mantenerId) {
            etClienteId.text?.clear()
        }
        etNombre.text?.clear()
        etEmail.text?.clear()
    }

    private fun toast(mensaje: String) {
        runOnUiThread { Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show() }
    }

    private fun log(mensaje: String) {
        Log.d("RALLY_DB_MANUAL", mensaje)
    }
}

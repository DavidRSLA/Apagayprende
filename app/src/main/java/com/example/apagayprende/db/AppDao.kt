package com.example.apagayprende.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update


@Dao
interface AppDao {

    @Insert
    suspend fun insertarCliente(cliente: Cliente)

    @Update
    suspend fun actualizarCliente(cliente: Cliente)

    @Delete
    suspend fun eliminarCliente(cliente: Cliente)

    @Query("SELECT * FROM clientes")
    suspend fun obtenerTodosLosClientes(): List<Cliente>

    @Query("SELECT * FROM clientes WHERE id = :id")
    suspend fun obtenerClientePorId(id: Int): Cliente?

    @Insert
    suspend fun insertarProducto(producto: Producto)

    @Update
    suspend fun actualizarProducto(producto: Producto)

    @Query("SELECT * FROM productos")
    suspend fun obtenerTodosLosProductos(): List<Producto>

    @Insert
    suspend fun insertarPedido(pedido: Pedido): Long

    @Insert
    suspend fun insertarPedidoDetalle(detalle: PedidoDetalle)

    @Query("SELECT * FROM pedidos")
    suspend fun obtenerTodosLosPedidos(): List<Pedido>

    data class TotalPedido(val total: Double)

    @Query("""
        SELECT SUM(p.precio * pd.cantidad) as total
        FROM pedido_detalles pd
        JOIN productos p ON pd.producto_id = p.id
        WHERE pd.pedido_id = :idPedido
    """)
    suspend fun calcularTotalPedido(idPedido: Int): TotalPedido?

    @Transaction
    suspend fun insertarPedidoConDetalles(pedido: Pedido, detalles: List<PedidoDetalle>) {

        val pedidoId = insertarPedido(pedido)

        detalles.forEach { detalle ->

            if (detalle.cantidad < 0) {
                throw IllegalArgumentException("La cantidad del producto no puede ser negativa.")
            }

            insertarPedidoDetalle(detalle.copy(pedido_id = pedidoId.toInt()))
        }
    }
}

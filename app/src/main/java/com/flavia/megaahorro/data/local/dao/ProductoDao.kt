package com.flavia.megaahorro.data.local.dao

import androidx.room.*
import com.flavia.megaahorro.data.local.entity.ProductoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductoDao {

    @Query("SELECT * FROM productos ORDER BY nombre ASC")
    fun obtenerProductos(): Flow<List<ProductoEntity>>

    @Query("SELECT * FROM productos WHERE id = :id")
    suspend fun obtenerProducto(id: String): ProductoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(producto: ProductoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(productos: List<ProductoEntity>)

    @Update
    suspend fun actualizar(producto: ProductoEntity)

    @Delete
    suspend fun eliminar(producto: ProductoEntity)

    @Query("DELETE FROM productos")
    suspend fun eliminarTodos()

    @Query("SELECT COUNT(*) FROM productos WHERE codigo = :codigo")
    suspend fun existeCodigo(codigo: String): Int

    @Query("SELECT COUNT(*) FROM productos WHERE codigo = :codigo AND id != :id")
    suspend fun existeCodigo(codigo: String, id: String): Int

    @Query("SELECT COUNT(*) FROM productos")
    fun countProductos(): kotlinx.coroutines.flow.Flow<Int>

    @Query("SELECT COUNT(*) FROM productos WHERE stock <= stockMinimo AND stock > 0")
    fun countStockBajo(): kotlinx.coroutines.flow.Flow<Int>

    @Query("SELECT COUNT(*) FROM productos WHERE stock = 0")
    fun countAgotados(): kotlinx.coroutines.flow.Flow<Int>

    @Query("SELECT * FROM productos WHERE codigo = :codigo LIMIT 1")
    suspend fun buscarPorCodigo(codigo: String): ProductoEntity?
}
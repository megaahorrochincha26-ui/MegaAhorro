package com.flavia.megaahorro.data.local.dao

import androidx.room.*
import com.flavia.megaahorro.data.local.entity.ProveedorEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProveedorDao {
    @Query("SELECT * FROM proveedores ORDER BY nombre ASC")
    fun obtenerProveedores(): Flow<List<ProveedorEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(proveedor: ProveedorEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(proveedores: List<ProveedorEntity>)

    @Update
    suspend fun actualizar(proveedor: ProveedorEntity)

    @Delete
    suspend fun eliminar(proveedor: ProveedorEntity)

    @Query("DELETE FROM proveedores")
    suspend fun eliminarTodos()

    @Query("SELECT * FROM proveedores WHERE id = :id")
    suspend fun obtenerPorId(id: String): ProveedorEntity?
}

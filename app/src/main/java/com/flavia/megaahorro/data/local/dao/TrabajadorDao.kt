package com.flavia.megaahorro.data.local.dao

import androidx.room.*
import com.flavia.megaahorro.data.local.entity.TrabajadorEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TrabajadorDao {

    @Query("SELECT * FROM trabajadores WHERE NOT eliminado ORDER BY nombres ASC")
    fun obtenerTrabajadores(): Flow<List<TrabajadorEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(trabajador: TrabajadorEntity)

    @Update
    suspend fun actualizar(trabajador: TrabajadorEntity)

    @Delete
    suspend fun eliminar(trabajador: TrabajadorEntity)

    @Query("SELECT COUNT(*) FROM trabajadores WHERE estado = 1 AND NOT eliminado")
    fun countTrabajadoresActivos(): kotlinx.coroutines.flow.Flow<Int>

    @Query("SELECT * FROM trabajadores WHERE id=:id")
    suspend fun obtenerPorId(id:String): TrabajadorEntity?

    @Query("SELECT COUNT(*) FROM trabajadores WHERE correo=:correo AND NOT eliminado")
    suspend fun existeCorreo(correo:String): Int

    @Query("DELETE FROM trabajadores WHERE correo=:correo AND eliminado")
    suspend fun limpiarEliminadoPorCorreo(correo: String)

}
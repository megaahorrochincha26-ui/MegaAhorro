package com.flavia.megaahorro.data.local.dao

import androidx.room.*
import com.flavia.megaahorro.data.local.entity.MovimientoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MovimientoDao {

    @Query("SELECT * FROM movimientos ORDER BY fecha DESC")
    fun obtenerMovimientos(): Flow<List<MovimientoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(movimiento: MovimientoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(movimientos: List<MovimientoEntity>)

    @Query("SELECT COUNT(*) FROM movimientos WHERE fecha >= :inicioDia")
    fun countMovimientosHoy(inicioDia: Long): kotlinx.coroutines.flow.Flow<Int>

    @Query("DELETE FROM movimientos")
    suspend fun eliminarTodos()
}
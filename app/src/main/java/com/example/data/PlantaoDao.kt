package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.model.PlantaoEntity
import kotlinx.coroutines.flow.Flow

/**
 * Interface Data Access Object (DAO) para acessar e gerenciar dados de plantões na tabela "plantoes".
 */
@Dao
interface PlantaoDao {

    // Retorna todos os plantões cadastrados, ideal para alimentar a visualização reativa do calendário
    @Query("SELECT * FROM plantoes ORDER BY data ASC")
    fun getAllPlantoes(): Flow<List<PlantaoEntity>>

    // Busca um plantão específico pela data ("yyyy-MM-dd")
    @Query("SELECT * FROM plantoes WHERE data = :data LIMIT 1")
    suspend fun getPlantaoByData(data: String): PlantaoEntity?

    // Busca um plantão específico pelo ID
    @Query("SELECT * FROM plantoes WHERE id = :id LIMIT 1")
    suspend fun getPlantaoById(id: Long): PlantaoEntity?

    // Insere ou atualiza um plantão (por se tratar de REPLACE, serve tanto para criação quanto edição se o ID bater)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlantao(plantao: PlantaoEntity): Long

    // Exclui um plantão por ID
    @Query("DELETE FROM plantoes WHERE id = :id")
    suspend fun deletePlantaoById(id: Long)

    // Exclui um registro específico do banco
    @Delete
    suspend fun deletePlantao(plantao: PlantaoEntity)
}

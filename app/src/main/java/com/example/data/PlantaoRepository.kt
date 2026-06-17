package com.example.data

import com.example.model.PlantaoEntity
import kotlinx.coroutines.flow.Flow

/**
 * Repositório que abstrai as operações de dados.
 * Conecta a UI (via ViewModel) com o banco de dados local com isolamento de responsabilidades.
 */
class PlantaoRepository(private val plantaoDao: PlantaoDao) {

    // Fornece um fluxo de dados observável com todos os plantões ordenados
    val allPlantoes: Flow<List<PlantaoEntity>> = plantaoDao.getAllPlantoes()

    /**
     * Busca um plantão por ID.
     */
    suspend fun getPlantaoById(id: Long): PlantaoEntity? {
        return plantaoDao.getPlantaoById(id)
    }

    /**
     * Busca um plantão por data no formato "yyyy-MM-dd".
     */
    suspend fun getPlantaoByData(data: String): PlantaoEntity? {
        return plantaoDao.getPlantaoByData(data)
    }

    /**
     * Insere ou atualiza um plantão no banco de dados.
     */
    suspend fun savePlantao(plantao: PlantaoEntity): Long {
        return plantaoDao.insertPlantao(plantao)
    }

    /**
     * Remove um plantão específico do banco de dados.
     */
    suspend fun deletePlantao(plantao: PlantaoEntity) {
        plantaoDao.deletePlantao(plantao)
    }

    /**
     * Remove um plantão por ID do banco de dados.
     */
    suspend fun deletePlantaoById(id: Long) {
        plantaoDao.deletePlantaoById(id)
    }
}

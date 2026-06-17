package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.PlantaoRepository
import com.example.model.PlantaoEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel que conecta a interface do usuário com a camada de dados (Repository).
 * Gerencia o estado dos plantões de maneira assíncrona e segura.
 */
class PlantaoViewModel(private val repository: PlantaoRepository) : ViewModel() {

    // Lista reativa de todos os plantões cadastrados, convertida em StateFlow para ser observada pela Compose UI
    val allPlantoes: StateFlow<List<PlantaoEntity>> = repository.allPlantoes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /**
     * Adiciona ou edita um plantão no banco de dados de maneira assíncrona nas coroutines.
     * @param id Se for 0, insere um novo. Se for um id existente, atualiza (REPLACE).
     * @param data Data no formato "yyyy-MM-dd".
     * @param tipo Tipo de turno ("DIURNO", "NOTURNO", "24H", "6H").
     * @param opcaoHorario Opção específica ("A" ou "B") para turnos de 24h ou 6h.
     * @param isExtra Indica se é plantão extra (ganha destaque visual).
     * @param observacoes Texto opcional com notas do enfermeiro.
     * @param onComplete Callback disparado após salvar com sucesso.
     */
    fun savePlantao(
        id: Long,
        data: String,
        tipo: String,
        opcaoHorario: String?,
        isExtra: Boolean,
        observacoes: String,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            val plantao = PlantaoEntity(
                id = id,
                data = data,
                tipo = tipo,
                opcaoHorario = opcaoHorario,
                isExtra = isExtra,
                observacoes = observacoes
            )
            repository.savePlantao(plantao)
            onComplete()
        }
    }

    /**
     * Exclui um plantão pelo ID de maneira assíncrona nas coroutines.
     * @param id ID do plantão a ser apagado.
     * @param onComplete Callback disparado após a remoção.
     */
    fun deletePlantaoById(id: Long, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.deletePlantaoById(id)
            onComplete()
        }
    }

    /**
     * Busca opcional de um plantão pela data diretamente na lista em memória reativa,
     * garantindo velocidade instantânea para renderizar cards sem precisar re-consultar o banco.
     */
    fun getPlantaoFromMemory(data: String): PlantaoEntity? {
        return allPlantoes.value.firstOrNull { it.data == data }
    }

    /**
     * Fábrica para criar o ViewModel instanciando suas dependências de forma limpa.
     */
    class Factory(private val context: Context) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(PlantaoViewModel::class.java)) {
                val db = AppDatabase.getDatabase(context)
                val repository = PlantaoRepository(db.plantaoDao())
                @Suppress("UNCHECKED_CAST")
                return PlantaoViewModel(repository) as T
            }
            throw IllegalArgumentException("Classe ViewModel desconhecida")
        }
    }
}

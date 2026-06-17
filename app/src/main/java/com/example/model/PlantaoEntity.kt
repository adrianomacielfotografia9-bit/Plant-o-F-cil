package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidade que representa um Plantão no banco de dados local (Room).
 * Armazena as informações de data, tipo de turno, opção de horário selecionada e se é um plantão extra.
 */
@Entity(tableName = "plantoes")
data class PlantaoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    // Data do plantão no formato "yyyy-MM-dd" para facilitar a correspondência no calendário
    val data: String,
    
    // Tipo de turno: "DIURNO", "NOTURNO", "24H", "6H"
    val tipo: String,
    
    // Opção de horário para turnos de 24h ou 6h:
    // Para 24H: "A" (07:00 às 07:00) ou "B" (18:00 às 18:00)
    // Para 6H: "A" (07:00 às 13:00) ou "B" (13:00 às 19:00)
    val opcaoHorario: String?,
    
    // Define se o plantão é considerado "Extra" (exibido com destaque visual de estrela e borda diferenciada)
    val isExtra: Boolean = false,
    
    // Observação opcional do plantão
    val observacoes: String = ""
) {
    /**
     * Retorna a descrição de horário legível com base no tipo e na opção selecionada.
     */
    fun getHorarioFormatado(): String {
        return when (tipo) {
            "DIURNO" -> "07:00 às 19:00"
            "NOTURNO" -> "19:00 às 07:00 (dia seguinte)"
            "24H" -> {
                if (opcaoHorario == "A") "07:00 às 07:00 (24 horas)"
                else "18:00 às 18:00 (24 horas)"
            }
            "6H" -> {
                if (opcaoHorario == "A") "07:00 às 13:00 (6 horas)"
                else "13:00 às 19:00 (6 horas)"
            }
            else -> ""
        }
    }
}

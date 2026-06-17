package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.QueryBuilder
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.PlantaoEntity
import com.example.viewmodel.PlantaoViewModel
import java.util.Locale

/**
 * Tela de Adição e Edição de Plantão.
 * Permite selecionar o tipo de turno, opções específicas de horário, marcar como Extra e escrever anotações.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditScreen(
    viewModel: PlantaoViewModel,
    dateStr: String,
    plantaoId: Long,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Busca a lista para ver se há coincidencia reativa
    val plantoes by viewModel.allPlantoes.collectAsStateWithLifecycle()

    // Encontrar o plantão atual, se houver
    val plantaoExistente = remember(plantoes, plantaoId, dateStr) {
        if (plantaoId > 0) {
            plantoes.firstOrNull { it.id == plantaoId }
        } else {
            plantoes.firstOrNull { it.data == dateStr }
        }
    }

    val isEditMode = plantaoExistente != null

    // Estados do Formulário
    var tipoSelecionado by remember { mutableStateOf(plantaoExistente?.tipo ?: "DIURNO") }
    
    // Inicializar opcaoHorario baseado no tipo
    var opcaoHorario by remember { mutableStateOf(plantaoExistente?.opcaoHorario ?: "A") }
    
    var isExtra by remember { mutableStateOf(plantaoExistente?.isExtra ?: false) }
    var observacoes by remember { mutableStateOf(plantaoExistente?.observacoes ?: "") }

    // Sincronizar estados ao carregar plantao existente assincronamente
    LaunchedEffect(plantaoExistente) {
        if (plantaoExistente != null) {
            tipoSelecionado = plantaoExistente.tipo
            opcaoHorario = plantaoExistente.opcaoHorario ?: "A"
            isExtra = plantaoExistente.isExtra
            observacoes = plantaoExistente.observacoes
        }
    }

    // Formatar data para exibição elegante em português (ex: "17 de Junho de 2026")
    val dataFormatada = remember(dateStr) {
        val partes = dateStr.split("-")
        if (partes.size == 3) {
            val ano = partes[0]
            val mesInt = partes[1].toInt() - 1
            val dia = partes[2].toInt()
            val nomeMes = getAppNameDoMes(mesInt)
            "$dia de $nomeMes de $ano"
        } else {
            dateStr
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditMode) "Editar Plantão" else "Adicionar Plantão",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Default.ArrowBack,
                            contentDescription = "Voltar"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        containerColor = CorFundoGlobal,
        modifier = modifier
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Cabeçalho de Data Selecionada
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = "Data",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Data Cadastrada",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = dataFormatada,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Seção 1: Selecionar Tipo de Turno (obrigatório)
            Text(
                text = "Selecione o Tipo de Turno",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            // Grid Customizada/Lista de Opções de Turno com Cartões Pasteis
            ShiftTypeSelector(
                selectedType = tipoSelecionado,
                onTypeSelected = { novoTipo ->
                    tipoSelecionado = novoTipo
                    // Reseta opção padrão de horário ao selecionar novo turno de 24h ou 6h
                    opcaoHorario = "A"
                }
            )

            // Seção 2: Opção de Horários Condicional para 24h ou 6h
            AnimatedVisibility(
                visible = tipoSelecionado == "24H" || tipoSelecionado == "6H",
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(top = 16.dp)) {
                    Text(
                        text = "Selecione o Horário de Trabalho",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    ConditionalOptionsSelector(
                        tipo = tipoSelecionado,
                        opcaoSelecionada = opcaoHorario,
                        onOpcaoSelected = { opcaoHorario = it }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Seção 3: Marcar como Extra (Visual diferenciado com borda e estrela)
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isExtra) Cor6H.copy(alpha = 0.5f) else Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = if (isExtra) 2.dp else 1.dp,
                    color = if (isExtra) CorExtra else Color(0xFFE2E8F0)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExtra = !isExtra }
                    .testTag("toggle_extra_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { isExtra = !isExtra },
                        modifier = Modifier.testTag("toggle_extra_button")
                    ) {
                        Icon(
                            imageVector = if (isExtra) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = "Marcar como Extra",
                            tint = if (isExtra) CorExtra else Color.Gray,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Plantão Extra",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isExtra) Cor6HTexto else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Ganha borda laranja e ícone de estrela nas visualizações do calendário.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }

                    Switch(
                        checked = isExtra,
                        onCheckedChange = { isExtra = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CorExtra,
                            checkedTrackColor = CorExtra.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.testTag("extra_switch")
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Seção 4: Notas / Observações
            Text(
                text = "Observações",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            OutlinedTextField(
                value = observacoes,
                onValueChange = { observacoes = it },
                placeholder = {
                    Text(
                        text = "Ex: Hospital Samaritano, UTI Adulto, com enfermeiro auxiliar...",
                        fontSize = 14.sp
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
                    .testTag("notes_input"),
                shape = RoundedCornerShape(12.dp),
                leadingIcon = { Icon(Icons.Default.Description, contentDescription = "Notas") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color(0xFFCBD5E1)
                ),
                minLines = 3
            )

            // Ações: Salvar / Excluir
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Se estiver no modo de edição, exibe botão de Excluir
                if (isEditMode) {
                    Button(
                        onClick = {
                            if (plantaoExistente != null) {
                                viewModel.deletePlantaoById(plantaoExistente.id) {
                                    onNavigateBack()
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("delete_button")
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Excluir")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Excluir", fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = {
                        val finalId = plantaoExistente?.id ?: 0L
                        viewModel.savePlantao(
                            id = finalId,
                            data = dateStr,
                            tipo = tipoSelecionado,
                            opcaoHorario = if (tipoSelecionado == "24H" || tipoSelecionado == "6H") opcaoHorario else null,
                            isExtra = isExtra,
                            observacoes = observacoes
                        ) {
                            onNavigateBack()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(if (isEditMode) 1f else 2f)
                        .height(52.dp)
                        .testTag("save_button")
                ) {
                    Icon(Icons.Default.Save, contentDescription = "Salvar")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Salvar", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Seletor visual de tipos de turno com cartões pintados nas cores solicitadas pelo usuário.
 */
@Composable
fun ShiftTypeSelector(
    selectedType: String,
    onTypeSelected: (String) -> Unit
) {
    val tipos = listOf(
        ShiftTypeData("DIURNO", "Diurno", "07h às 19h", CorDiurno, CorDiurnoTexto),
        ShiftTypeData("NOTURNO", "Noturno", "19h às 07h", CorNoturno, CorNoturnoTexto),
        ShiftTypeData("24H", "24 Horas", "Duração de 24h", Cor24H, Cor24HTexto),
        ShiftTypeData("6H", "6 Horas", "Duração de 6h", Cor6H, Cor6HTexto)
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        tipos.forEach { item ->
            val isSelected = selectedType == item.id

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) item.bg else Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = if (isSelected) 2.5.dp else 1.dp,
                    color = if (isSelected) item.accent else Color(0xFFE2E8F0)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onTypeSelected(item.id) }
                    .testTag("shift_type_card_${item.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = item.label,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = if (isSelected) item.accent else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = item.sub,
                            fontSize = 12.sp,
                            color = if (isSelected) item.accent.copy(alpha = 0.82f) else Color.Gray
                        )
                    }

                    RadioButton(
                        selected = isSelected,
                        onClick = { onTypeSelected(item.id) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = item.accent,
                            unselectedColor = Color.Gray
                        ),
                        modifier = Modifier.testTag("radio_button_${item.id}")
                    )
                }
            }
        }
    }
}

/**
 * Opções de horário condicionais exibidas dinamicamente apenas para turnos de 24h ou 6h.
 */
@Composable
fun ConditionalOptionsSelector(
    tipo: String,
    opcaoSelecionada: String,
    onOpcaoSelected: (String) -> Unit
) {
    val opcoes = if (tipo == "24H") {
        listOf(
            SubOptionData("A", "Opção A", "Entrada às 07:00", "Saída às 07:00 do próximo dia"),
            SubOptionData("B", "Opção B", "Entrada às 18:00", "Saída às 18:00 do próximo dia")
        )
    } else {
        listOf(
            SubOptionData("A", "Opção A", "07:00 às 13:00", "Turno matutino de 6h"),
            SubOptionData("B", "Opção B", "13:00 às 19:00", "Turno vespertino de 6h")
        )
    }

    val themeColor = if (tipo == "24H") Cor24HTexto else Cor6HTexto
    val themeBg = if (tipo == "24H") Cor24H else Cor6H

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        opcoes.forEach { item ->
            val isSelected = opcaoSelecionada == item.id

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) themeBg else Color.whiteAndGray()
                ),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) themeColor else Color(0xFFE2E8F0)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpcaoSelected(item.id) }
                    .testTag("sub_option_card_${item.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.QueryBuilder,
                        contentDescription = "Relógio",
                        tint = if (isSelected) themeColor else Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${item.label}: ${item.timeLabel}",
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) themeColor else MaterialTheme.colorScheme.onSurface,
                            fontSize = 14.sp
                        )
                        Text(
                            text = item.desc,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            fontSize = 11.sp
                        )
                    }

                    RadioButton(
                        selected = isSelected,
                        onClick = { onOpcaoSelected(item.id) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = themeColor
                        ),
                        modifier = Modifier.testTag("sub_radio_${item.id}")
                    )
                }
            }
        }
    }
}

/**
 * Classes utilitárias puras para dados de navegação e form.
 */
data class ShiftTypeData(
    val id: String,
    val label: String,
    val sub: String,
    val bg: Color,
    val accent: Color
)

data class SubOptionData(
    val id: String,
    val label: String,
    val timeLabel: String,
    val desc: String
)

@Composable
fun Color.Companion.whiteAndGray() = Color.White

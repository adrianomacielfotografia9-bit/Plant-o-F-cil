package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.QueryBuilder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.PlantaoEntity
import com.example.viewmodel.PlantaoViewModel
import java.util.Calendar
import java.util.Locale

// Paleta de cores pasteis e de destaque "Professional Polish"
val CorFundoGlobal = Color(0xFFF8FAFC) // Slate background do Design HTML
val CorDiurno = Color(0xFFE3F2FD) // Azul claro suave
val CorDiurnoTexto = Color(0xFF1E88E5) // Azul de alto contraste
val CorNoturno = Color(0xFFEDE7F6) // Roxo claro suave
val CorNoturnoTexto = Color(0xFF5E35B1) // Roxo de alto contraste
val Cor24H = Color(0xFFE0F2F1) // Verde menta suave
val Cor24HTexto = Color(0xFF00796B) // Verde de alto contraste
val Cor6H = Color(0xFFFFF3E0) // Amarelo/Laranja suave
val Cor6HTexto = Color(0xFFE65100) // Amarelo/Laranja de alto contraste
val CorExtra = Color(0xFFFF9800) // Laranja vibrante para extras e estrelas
val CorBordaExtra = Color(0xFFFB923C) // Laranja suave

/**
 * Tela principal do calendário mensal de plantões "Plantão Fácil".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    viewModel: PlantaoViewModel,
    onNavigateToAddPlantao: (String) -> Unit,
    onNavigateToEditPlantao: (Long, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val plantoes by viewModel.allPlantoes.collectAsStateWithLifecycle()

    // Estado da navegação entre Abas: "agenda" ou "ganhos"
    var selectedTab by remember { mutableStateOf("agenda") }

    // Estado do mês e ano visualizados atualmente no calendário
    val calendarInstance = remember { Calendar.getInstance() }
    var currentYear by remember { mutableStateOf(calendarInstance.get(Calendar.YEAR)) }
    var currentMonth by remember { mutableStateOf(calendarInstance.get(Calendar.MONTH)) }

    // Obter dias do mês atual e o primeiro dia da semana para montar a grade
    val daysList = remember(currentYear, currentMonth) {
        getDaysForCalendar(currentYear, currentMonth)
    }

    // Filtrar os plantões do mês selecionado para estatísticas e exibição
    val monthPrefix = remember(currentYear, currentMonth) {
        String.format(Locale.US, "%04d-%02d", currentYear, currentMonth + 1)
    }
    val plantoesDoMesSelected = remember(plantoes, monthPrefix) {
        plantoes.filter { it.data.startsWith(monthPrefix) }
    }

    // Identificar a data de hoje formatada
    val hojeInstance = remember { Calendar.getInstance() }
    val hojeStr = remember {
        String.format(
            Locale.US,
            "%04d-%02d-%02d",
            hojeInstance.get(Calendar.YEAR),
            hojeInstance.get(Calendar.MONTH) + 1,
            hojeInstance.get(Calendar.DAY_OF_MONTH)
        )
    }

    // Dia selecionado atualmente (começa com o dia de hoje)
    var selectedDateStr by remember { mutableStateOf(hojeStr) }

    // Se mudou de mês/ano, atualiza o dia selecionado correspondente a esse mês (dia 1)
    LaunchedEffect(currentYear, currentMonth) {
        val partes = selectedDateStr.split("-")
        if (partes.size == 3) {
            val mesDesejado = currentMonth + 1
            if (partes[1].toInt() != mesDesejado || partes[0].toInt() != currentYear) {
                selectedDateStr = String.format(Locale.US, "%04d-%02d-01", currentYear, mesDesejado)
            }
        }
    }

    // Memória do plantão do dia selecionado
    val plantaoDoDiaSelecionado = remember(plantoes, selectedDateStr) {
        plantoes.firstOrNull { it.data == selectedDateStr }
    }

    // Cálculos estatísticos na hora reativa
    val totalPlantoes = plantoesDoMesSelected.size
    val totalExtras = plantoesDoMesSelected.count { it.isExtra }
    val estimativaHoras = plantoesDoMesSelected.sumOf { p ->
        when (p.tipo) {
            "DIURNO", "NOTURNO" -> 12
            "24H" -> 24
            "6H" -> 6
            else -> 0
        }
    }

    val nomeMes = remember(currentMonth) {
        getAppNameDoMes(currentMonth)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MedicalServices,
                            contentDescription = "Ícone de Enfermaria",
                            tint = Color(0xFF1E88E5),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Plantão Fácil",
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp,
                            color = Color(0xFF1E293B), // Cor do Design HTML #1E293B
                            modifier = Modifier.testTag("app_title")
                        )
                    }
                },
                actions = {
                    // Avatar do Usuário do Design HTML no canto direito superior
                    Box(
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .size(36.dp)
                            .background(Color(0xFFE3F2FD), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Perfil",
                            tint = Color(0xFF1E88E5),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color(0xFF1E293B)
                )
            )
        },
        containerColor = CorFundoGlobal,
        bottomBar = {
            // Footer refinado do Design HTML com "Agenda" e "Ganhos" + FAB de ação integrado
            Surface(
                color = Color.White,
                tonalElevation = 8.dp,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Container dos botões das Abas
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        // Aba 1: Agenda
                        Column(
                            modifier = Modifier
                                .clickable { selectedTab = "agenda" }
                                .padding(4.dp)
                                .testTag("tab_agenda"),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = "Agenda",
                                tint = if (selectedTab == "agenda") Color(0xFF1E88E5) else Color(0xFF94A3B8),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Agenda",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedTab == "agenda") Color(0xFF1E88E5) else Color(0xFF94A3B8)
                            )
                        }

                        // Aba 2: Ganhos
                        Column(
                            modifier = Modifier
                                .clickable { selectedTab = "ganhos" }
                                .padding(4.dp)
                                .testTag("tab_ganhos"),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.TrendingUp,
                                contentDescription = "Ganhos",
                                tint = if (selectedTab == "ganhos") Color(0xFF1E88E5) else Color(0xFF94A3B8),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Ganhos",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedTab == "ganhos") Color(0xFF1E88E5) else Color(0xFF94A3B8)
                            )
                        }
                    }

                    // Botão Flutuante (FAB) do canto direito integrado ao Footer para adição rápida
                    Button(
                        onClick = {
                            onNavigateToAddPlantao(selectedDateStr)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1E88E5),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .size(54.dp)
                            .testTag("quick_add_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Adicionar",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        },
        modifier = modifier
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (selectedTab == "agenda") {
                // Conteúdo Principal: Calendário e Escolha do Dia
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                ) {
                    Spacer(modifier = Modifier.height(8.dp))

                    // Seletor de Mês e Ano do topo do calendário
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    if (currentMonth == 0) {
                                        currentMonth = 11
                                        currentYear--
                                    } else {
                                        currentMonth--
                                    }
                                },
                                modifier = Modifier.testTag("prev_month_button")
                            ) {
                                Icon(Icons.Default.ChevronLeft, contentDescription = "Mês Anterior", tint = Color(0xFF1E293B))
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$nomeMes $currentYear",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF1E293B)
                                )
                                Text(
                                    text = "Toque em um dia para ver detalhes",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF64748B)
                                )
                            }

                            IconButton(
                                onClick = {
                                    if (currentMonth == 11) {
                                        currentMonth = 0
                                        currentYear++
                                    } else {
                                        currentMonth++
                                    }
                                },
                                modifier = Modifier.testTag("next_month_button")
                            ) {
                                Icon(Icons.Default.ChevronRight, contentDescription = "Próximo Mês", tint = Color(0xFF1E293B))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Grade do Calendário (Dias da Semana + Dias do Mês)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            // Cabeçalho dos dias da semana
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 6.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                val diasSemana = listOf("DOM", "SEG", "TER", "QUA", "QUI", "SEX", "SÁB")
                                diasSemana.forEach { dia ->
                                    Text(
                                        text = dia,
                                        modifier = Modifier.weight(1f),
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        fontWeight = FontWeight.Black,
                                        color = if (dia == "DOM") CorExtra else Color(0xFF94A3B8)
                                    )
                                }
                            }

                            Divider(color = Color(0xFFF1F5F9), thickness = 1.dp, modifier = Modifier.padding(bottom = 6.dp))

                            // Grade de dias do mês de 6 linhas flexível
                            val totalCells = daysList.size
                            val rowsCount = (totalCells + 6) / 7
                            val totalGridHeight = (rowsCount * 56).dp

                            Box(modifier = Modifier.height(totalGridHeight)) {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(7),
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    userScrollEnabled = false
                                ) {
                                    items(daysList) { diaCalendar ->
                                        if (diaCalendar.dia == 0) {
                                            Box(modifier = Modifier.aspectRatio(1f))
                                        } else {
                                            val cellDateStr = String.format(
                                                Locale.US,
                                                "%04d-%02d-%02d",
                                                currentYear,
                                                currentMonth + 1,
                                                diaCalendar.dia
                                            )

                                            val plantao = plantoes.firstOrNull { it.data == cellDateStr }
                                            val isSelected = selectedDateStr == cellDateStr

                                            CalendarDayCell(
                                                dia = diaCalendar.dia,
                                                isHoje = diaCalendar.isHoje,
                                                plantao = plantao,
                                                isSelected = isSelected,
                                                onClick = {
                                                    selectedDateStr = cellDateStr
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Seção de Detalhes do Dia Selecionado (Inspirado no Design HTML "Detalhes do Dia")
                    val labelFormatadoDia = remember(selectedDateStr) {
                        val partes = selectedDateStr.split("-")
                        if (partes.size == 3) {
                            "${partes[2]}/${partes[1]}"
                        } else {
                            ""
                        }
                    }

                    Text(
                        text = "Detalhes do Dia ($labelFormatadoDia)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF94A3B8), // Cor slate-400 do design
                        modifier = Modifier
                            .padding(start = 4.dp, bottom = 6.dp)
                            .testTag("day_details_header")
                    )

                    ChosenDayDetailsCard(
                        plantao = plantaoDoDiaSelecionado,
                        onEdit = {
                            if (plantaoDoDiaSelecionado != null) {
                                onNavigateToEditPlantao(plantaoDoDiaSelecionado.id, selectedDateStr)
                            } else {
                                onNavigateToAddPlantao(selectedDateStr)
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Resumo do Mês
                    SummaryDashboardSection(
                        totalPlantoes = totalPlantoes,
                        totalExtras = totalExtras,
                        estimativaHoras = estimativaHoras
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }
            } else {
                // ABA GERENCIAL DE GANHOS (Interactive Earnings Dashboard)
                EstatisticasGanhosTab(
                    plantoesDoMesSelected = plantoesDoMesSelected,
                    totalPlantoes = totalPlantoes,
                    totalExtras = totalExtras,
                    estimativaHoras = estimativaHoras,
                    onNavigateToEdit = { id, dataStr -> onNavigateToEditPlantao(id, dataStr) }
                )
            }
        }
    }
}

/**
 * Célula individual do dia no calendário mensal.
 */
@Composable
fun CalendarDayCell(
    dia: Int,
    isHoje: Boolean,
    plantao: PlantaoEntity?,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasPlantao = plantao != null
    val isExtra = plantao?.isExtra == true

    // Cores pasteis polidas base de acordo com as especificações do enfermeiro
    val backgroundColor = when (plantao?.tipo) {
        "DIURNO" -> CorDiurno
        "NOTURNO" -> CorNoturno
        "24H" -> Cor24H
        "6H" -> Cor6H
        else -> Color.Transparent
    }

    val contentColor = when (plantao?.tipo) {
        "DIURNO" -> CorDiurnoTexto
        "NOTURNO" -> CorNoturnoTexto
        "24H" -> Cor24HTexto
        "6H" -> Cor6HTexto
        else -> Color(0xFF1E293B)
    }

    // Se estiver selecionado, ganha borda destacada e sombra (como ring-2 ring-[#2196F3] do mockup)
    val borderStroke = if (isSelected) {
        BorderStroke(2.5.dp, Color(0xFF1E88E5))
    } else if (hasPlantao && isExtra) {
        BorderStroke(2.dp, CorExtra) // Borda laranjada diferenciada para extra do design
    } else if (isHoje) {
        BorderStroke(1.5.dp, Color(0xFF94A3B8).copy(alpha = 0.5f))
    } else {
        BorderStroke(1.dp, Color(0xFFF1F5F9))
    }

    val corTextoDia = if (isSelected && !hasPlantao) {
        Color(0xFF1E88E5)
    } else if (hasPlantao) {
        contentColor
    } else {
        Color(0xFF1E293B)
    }

    Card(
        border = borderStroke,
        colors = CardDefaults.cardColors(
            containerColor = if (hasPlantao) backgroundColor else Color.White
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .aspectRatio(1f)
            .padding(1.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .testTag("day_cell_$dia")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(2.dp)
        ) {
            // Estrelinha superior no plantao Extra
            if (isExtra) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Premium/Extra",
                    tint = CorExtra,
                    modifier = Modifier
                        .size(10.dp)
                        .align(Alignment.TopEnd)
                        .padding(top = 2.dp, end = 2.dp)
                )
            }

            // Número do Dia centralizado com círculo estético
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(
                        color = if (isHoje && !hasPlantao) Color(0xFFE2E8F0) else Color.Transparent,
                        shape = CircleShape
                    )
                    .align(Alignment.Center),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = dia.toString(),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 13.sp,
                        fontWeight = if (isHoje || hasPlantao || isSelected) FontWeight.Black else FontWeight.Medium
                    ),
                    color = corTextoDia,
                    textAlign = TextAlign.Center
                )
            }

            // Dot estético para identificação do plantão abaixo do número como no mockup Tailwind
            if (hasPlantao) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .background(contentColor, CircleShape)
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 2.dp)
                )
            }
        }
    }
}

/**
 * Card contendo os detalhes do plantão do dia individual selecionado.
 * Implementa de forma idêntica o visual do mockup HTML.
 */
@Composable
fun ChosenDayDetailsCard(
    plantao: PlantaoEntity?,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (plantao != null) {
        val isExtra = plantao.isExtra

        val itemColor = when (plantao.tipo) {
            "DIURNO" -> CorDiurnoTexto
            "NOTURNO" -> CorNoturnoTexto
            "24H" -> Cor24HTexto
            "6H" -> Cor6HTexto
            else -> Color(0xFF1E88E5)
        }

        val itemBgColor = when (plantao.tipo) {
            "DIURNO" -> CorDiurno
            "NOTURNO" -> CorNoturno
            "24H" -> Cor24H
            "6H" -> Cor6H
            else -> Color(0xFFE3F2FD)
        }

        val appIcon = when (plantao.tipo) {
            "DIURNO" -> Icons.Default.WbSunny
            "NOTURNO" -> Icons.Default.NightsStay
            "24H" -> Icons.Default.HourglassEmpty
            "6H" -> Icons.Default.Schedule
            else -> Icons.Default.QueryBuilder
        }

        val nameOfShift = when (plantao.tipo) {
            "DIURNO" -> "Plantão Diurno"
            "NOTURNO" -> "Plantão Noturno"
            "24H" -> "Plantão de 24 Horas"
            "6H" -> "Plantão de 6 Horas"
            else -> "Plantão de Enfermagem"
        }

        // Borda laranja do extra como mostrada no mockup css
        val sideBorder = if (isExtra) BorderStroke(2.dp, CorExtra) else BorderStroke(1.dp, Color(0xFFF1F5F9))

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = sideBorder,
            shape = RoundedCornerShape(20.dp),
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .testTag("details_card_shift")
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                // Estrela laranja flutuante no canto superior se extra
                if (isExtra) {
                    Box(
                        modifier = Modifier.align(Alignment.TopEnd)
                    ) {
                        Text("⭐", fontSize = 18.sp)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Círculo com o ícone do turno do enfermeiro
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(itemBgColor, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = appIcon,
                                contentDescription = "Tipo do Turno",
                                tint = itemColor,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column {
                            Text(
                                text = nameOfShift,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF1E293B),
                                fontSize = 16.sp
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = plantao.getHorarioFormatado(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF64748B)
                                )
                                if (isExtra) {
                                    Text(
                                        text = "  •  ",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF64748B)
                                    )
                                    Text(
                                        text = "EXTRA",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Cor6HTexto
                                    )
                                }
                            }
                            // Exibição opcional de observação cadastrada
                            if (plantao.observacoes.isNotEmpty()) {
                                Text(
                                    text = "\"${plantao.observacoes}\"",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    fontWeight = FontWeight.Medium,
                                    color = Color.Gray,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                    }

                    // Botão de Editar do mockup
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFFF1F5F9), CircleShape)
                            .testTag("edit_shift_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar",
                            tint = Color(0xFF64748B),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    } else {
        // Estado Vazio: Nenhum plantão no dia
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
            shape = RoundedCornerShape(20.dp),
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .testTag("details_card_empty")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Livre de plantão neste dia!",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF475569)
                )
                Text(
                    text = "Aproveite para descansar ou adicione uma nova escala de trabalho.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF94A3B8),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                )

                Button(
                    onClick = onEdit,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE3F2FD),
                        contentColor = Color(0xFF1E88E5)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(38.dp)
                        .testTag("add_shift_empty_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Adicionar",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Escalar Plantão",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

/**
 * Painel consolidado com estatísticas mensais e estimativas para o profissional.
 */
@Composable
fun SummaryDashboardSection(
    totalPlantoes: Int,
    totalExtras: Int,
    estimativaHoras: Int
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .testTag("summary_dashboard")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Text(
                text = "Resumo do Mês",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Black,
                color = Color(0xFF1E293B),
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Total do Plantões
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = totalPlantoes.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF1E88E5)
                    )
                    Text(
                        text = "Plantões",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF64748B),
                        fontWeight = FontWeight.Bold
                    )
                }

                // Plantões Extras
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = totalExtras.toString(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = CorExtra
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Extras",
                            tint = CorExtra,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = "Extras",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF64748B),
                        fontWeight = FontWeight.Bold
                    )
                }

                // Total de Horas Estimado
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${estimativaHoras}h",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = Cor24HTexto
                    )
                    Text(
                        text = "Total Horas",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF64748B),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * Aba Gerencial Interativa de Ganhos baseada em dados reais dos plantões.
 */
@Composable
fun EstatisticasGanhosTab(
    plantoesDoMesSelected: List<PlantaoEntity>,
    totalPlantoes: Int,
    totalExtras: Int,
    estimativaHoras: Int,
    onNavigateToEdit: (Long, String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Configurações e estados locais para o simulador financeiro
    var valorHoraStr by remember { mutableStateOf("45") }
    var valorBonusExtraStr by remember { mutableStateOf("120") }

    val valorHora = valorHoraStr.toDoubleOrNull() ?: 0.0
    val valorBonus = valorBonusExtraStr.toDoubleOrNull() ?: 0.0

    // Cálculo dinâmico em tempo real
    val ganhosHorasNormais = estimativaHoras * valorHora
    val ganhosBonusExtras = totalExtras * valorBonus
    val totalGanhos = ganhosHorasNormais + ganhosBonusExtras

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Cabeçalho da aba de Finanças
        Text(
            text = "Análise Financeira do Mês",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Black,
            color = Color(0xFF1E293B)
        )
        Text(
            text = "Valores estimados baseados em suas horas e horas extras escaladas.",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF64748B),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Card Principal de Ganhos Estimados
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)), // Fundo escuro premium
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ESTIMATIVAS DO MÊS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF94A3B8)
                    )
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF00796B), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Ativo",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = String.format(Locale.getDefault(), "R$ %.2f", totalGao(totalGanhos)),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    modifier = Modifier.testTag("earnings_total")
                )

                Text(
                    text = "Total bruto acumulado com escalas",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF94A3B8)
                )

                Divider(color = Color(0xFF334155), thickness = 1.dp, modifier = Modifier.padding(vertical = 14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "Horas Trabalhadas", fontSize = 11.sp, color = Color(0xFF94A3B8))
                        Text(text = "${estimativaHoras}h totais", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "Adicional de Extras", fontSize = 11.sp, color = Color(0xFF94A3B8))
                        Text(text = String.format(Locale.getDefault(), "+ R$ %.2f", ganhosBonusExtras), fontWeight = FontWeight.Bold, color = Color(0xFFFB923C))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Card para Configurar Taxas / Valores Individuais
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Ajustar Valores de Referência",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF1E293B),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Preço da Hora Trabalhada
                    OutlinedTextField(
                        value = valorHoraStr,
                        onValueChange = { valorHoraStr = it },
                        label = { Text("Valor/Hora (R$)", fontSize = 11.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_valor_hora"),
                        prefix = { Text("R$ ") }
                    )

                    // Bônus do Plantão Extra
                    OutlinedTextField(
                        value = valorBonusExtraStr,
                        onValueChange = { valorBonusExtraStr = it },
                        label = { Text("Adicional/Extra (R$)", fontSize = 11.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_valor_extra"),
                        prefix = { Text("R$ ") }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Histórico Simplificado dos Lançamentos do Mês
        Text(
            text = "Lista de Lançamentos do Mês",
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E293B),
            modifier = Modifier.padding(start = 2.dp, bottom = 8.dp)
        )

        if (plantoesDoMesSelected.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Não há plantões neste mês para listar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                plantoesDoMesSelected.forEach { plantao ->
                    val plantaoHoras = when (plantao.tipo) {
                        "DIURNO", "NOTURNO" -> 12
                        "24H" -> 24
                        "6H" -> 6
                        else -> 0
                    }

                    val plantaoGanhos = (plantaoHoras * valorHora) + (if (plantao.isExtra) valorBonus else 0.0)

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToEdit(plantao.id, plantao.data) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(
                                            color = when (plantao.tipo) {
                                                "DIURNO" -> CorDiurnoTexto
                                                "NOTURNO" -> CorNoturnoTexto
                                                "24H" -> Cor24HTexto
                                                else -> Cor6HTexto
                                            },
                                            shape = CircleShape
                                        )
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    val formattedDatePartStr = try {
                                        val partes = plantao.data.split("-")
                                        "${partes[2]}/${partes[1]}"
                                    } catch (e: Exception) {
                                        plantao.data
                                    }
                                    Text(
                                        text = "${plantao.tipo} - $formattedDatePartStr",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF1E293B)
                                    )
                                    Text(
                                        text = "${plantaoHoras}h acumuladas" + if (plantao.isExtra) " • Extra" else " • Regular",
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )
                                }
                            }

                            Text(
                                text = String.format(Locale.getDefault(), "R$ %.2f", plantaoGanhos),
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                color = Color(0xFF0F172A)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

// Helper to secure double values
fun totalGao(v: Double): Double = if (v.isNaN() || v.isInfinite()) 0.0 else v

/**
 * Representa um dia individual da grade do calendário com metadados adicionais.
 */
data class CalendarDay(val dia: Int, val isHoje: Boolean)

/**
 * Auxiliar para calcular quais dias preenchem o calendário mensal de 7 colunas.
 * Retorna os dias do mês atual e preenche os vazios do início com 0.
 */
fun getDaysForCalendar(year: Int, month: Int): List<CalendarDay> {
    val list = mutableListOf<CalendarDay>()

    val calendar = Calendar.getInstance()
    val hojeYear = calendar.get(Calendar.YEAR)
    val hojeMonth = calendar.get(Calendar.MONTH)
    val hojeDay = calendar.get(Calendar.DAY_OF_MONTH)

    calendar.set(Calendar.YEAR, year)
    calendar.set(Calendar.MONTH, month)
    calendar.set(Calendar.DAY_OF_MONTH, 1)

    val primeiroDiaSemana = calendar.get(Calendar.DAY_OF_WEEK)
    val maxDias = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

    val celulasVaziasIniciais = primeiroDiaSemana - 1
    for (i in 0 until celulasVaziasIniciais) {
        list.add(CalendarDay(0, false))
    }

    for (dia in 1..maxDias) {
        val isHoje = (year == hojeYear && month == hojeMonth && dia == hojeDay)
        list.add(CalendarDay(dia, isHoje))
    }

    return list
}

/**
 * Tradução simples dos meses em português.
 */
fun getAppNameDoMes(month: Int): String {
    return when (month) {
        0 -> "Janeiro"
        1 -> "Fevereiro"
        2 -> "Março"
        3 -> "Abril"
        4 -> "Maio"
        5 -> "Junho"
        6 -> "Julho"
        7 -> "Agosto"
        8 -> "Setembro"
        9 -> "Outubro"
        10 -> "Novembro"
        11 -> "Dezembro"
        else -> ""
    }
}
